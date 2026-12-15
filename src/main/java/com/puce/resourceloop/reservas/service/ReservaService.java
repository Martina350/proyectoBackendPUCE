package com.puce.resourceloop.reservas.service;

import com.puce.resourceloop.inventario.api.EstadoUnidad;
import com.puce.resourceloop.inventario.api.EstadoUnidadCambiado;
import com.puce.resourceloop.inventario.api.InventarioApi;
import com.puce.resourceloop.inventario.api.UnidadResumen;
import com.puce.resourceloop.reservas.api.EstadoReserva;
import com.puce.resourceloop.reservas.api.ReservaApi;
import com.puce.resourceloop.reservas.api.ReservaCancelada;
import com.puce.resourceloop.reservas.api.ReservaCreada;
import com.puce.resourceloop.reservas.api.ReservaResumen;
import com.puce.resourceloop.reservas.dto.CrearReservaRequest;
import com.puce.resourceloop.reservas.dto.ReservaResponse;
import com.puce.resourceloop.reservas.model.Reserva;
import com.puce.resourceloop.reservas.model.ReservaItem;
import com.puce.resourceloop.reservas.repository.ReservaItemRepository;
import com.puce.resourceloop.reservas.repository.ReservaRepository;
import com.puce.resourceloop.shared.error.BusinessRuleException;
import com.puce.resourceloop.shared.error.ConflictException;
import com.puce.resourceloop.shared.error.NotFoundException;
import com.puce.resourceloop.shared.security.UsuarioAutenticado;
import com.puce.resourceloop.usuarios.model.Rol;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Casos de uso de reservas: todo o nada, sin superposición. */
@Service
@Transactional
public class ReservaService implements ReservaApi {

    private static final String RESTRICCION_SOLAPAMIENTO = "ex_reserva_item_sin_solapamiento";

    private final ReservaRepository reservas;
    private final ReservaItemRepository items;
    private final InventarioApi inventario;
    private final ApplicationEventPublisher eventos;

    public ReservaService(ReservaRepository reservas, ReservaItemRepository items,
                          InventarioApi inventario, ApplicationEventPublisher eventos) {
        this.reservas = reservas;
        this.items = items;
        this.inventario = inventario;
        this.eventos = eventos;
    }

    /**
     * Crea la reserva en una sola transacción: si un item choca con otra reserva, PostgreSQL rechaza
     * el INSERT, se informa qué equipo falló y se revierte todo lo insertado antes.
     */
    @PreAuthorize("hasRole('SOLICITANTE')")
    public ReservaResponse crear(CrearReservaRequest request) {
        if (!request.fin().isAfter(request.inicio())) {
            throw new BusinessRuleException("fin debe ser posterior a inicio");
        }
        if (new HashSet<>(request.unidadIds()).size() != request.unidadIds().size()) {
            throw new BusinessRuleException("La reserva repite una unidad");
        }
        List<UnidadResumen> unidades = request.unidadIds().stream().map(inventario::obtenerUnidad).toList();
        for (UnidadResumen u : unidades) {
            if (u.estado() != EstadoUnidad.OPERATIVA) {
                throw new BusinessRuleException("La unidad " + u.codigo() + " no está disponible: " + u.estado());
            }
        }

        UUID solicitanteId = UsuarioAutenticado.actual().id();
        Reserva reserva = new Reserva();
        reserva.setSolicitanteId(solicitanteId);
        reserva.setEstado(EstadoReserva.CONFIRMADA);
        reserva.setInicio(request.inicio());
        reserva.setFin(request.fin());
        reserva = reservas.save(reserva);

        List<ReservaItem> creados = new ArrayList<>();
        for (UnidadResumen u : unidades) {
            ReservaItem item = new ReservaItem();
            item.setReserva(reserva);
            item.setUnidadId(u.id());
            item.setInicio(request.inicio());
            item.setFin(request.fin());
            item.setActivo(true);
            try {
                creados.add(items.saveAndFlush(item));
            } catch (DataIntegrityViolationException ex) {
                if (esSolapamiento(ex)) {
                    throw new ConflictException("La unidad " + u.codigo() + " ya está reservada en ese horario");
                }
                throw ex;
            }
        }
        eventos.publishEvent(new ReservaCreada(reserva.getId(), solicitanteId, request.unidadIds(),
                request.inicio(), request.fin()));
        return ReservaResponse.desde(reserva, creados);
    }

    @PreAuthorize("hasAnyRole('SOLICITANTE', 'ENCARGADO', 'ADMIN_ORG')")
    @Transactional(readOnly = true)
    public Page<ReservaResponse> listar(Pageable pageable) {
        UsuarioAutenticado actor = UsuarioAutenticado.actual();
        Page<Reserva> pagina = actor.rol() == Rol.SOLICITANTE
                ? reservas.findBySolicitanteId(actor.id(), pageable)
                : reservas.findAll(pageable);
        List<UUID> ids = pagina.getContent().stream().map(Reserva::getId).toList();
        Map<UUID, List<ReservaItem>> porReserva = ids.isEmpty() ? Map.of()
                : items.findByReservaIds(ids).stream().collect(Collectors.groupingBy(i -> i.getReserva().getId()));
        return pagina.map(r -> ReservaResponse.desde(r, porReserva.getOrDefault(r.getId(), List.of())));
    }

    @PreAuthorize("hasAnyRole('SOLICITANTE', 'ENCARGADO', 'ADMIN_ORG')")
    @Transactional(readOnly = true)
    public ReservaResponse obtener(UUID id) {
        Reserva reserva = buscarVisible(id);
        return ReservaResponse.desde(reserva, items.findByReservaIds(List.of(id)));
    }

    /** Cancela una reserva CONFIRMADA y libera su rango desactivando los items. */
    @PreAuthorize("hasAnyRole('SOLICITANTE', 'ENCARGADO', 'ADMIN_ORG')")
    public ReservaResponse cancelar(UUID id) {
        Reserva reserva = buscarVisible(id);
        if (reserva.getEstado() != EstadoReserva.CONFIRMADA) {
            throw new BusinessRuleException("Solo se puede cancelar una reserva CONFIRMADA, y esta está " + reserva.getEstado());
        }
        reserva.setEstado(EstadoReserva.CANCELADA);
        List<ReservaItem> lista = items.findByReservaIds(List.of(id));
        lista.forEach(i -> i.setActivo(false));
        eventos.publishEvent(new ReservaCancelada(id, reserva.getSolicitanteId(),
                lista.stream().map(ReservaItem::getUnidadId).toList()));
        return ReservaResponse.desde(reserva, lista);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservaResumen obtenerReserva(UUID id) {
        Reserva reserva = reservas.findById(id).orElseThrow(() -> new NotFoundException("Reserva no encontrada"));
        List<UUID> unidadIds = items.findByReservaIds(List.of(id)).stream().map(ReservaItem::getUnidadId).toList();
        return new ReservaResumen(reserva.getId(), reserva.getSolicitanteId(), reserva.getEstado(), unidadIds);
    }

    @Override
    public void marcarEntregada(UUID id) {
        cambiarEstadoReserva(id, EstadoReserva.CONFIRMADA, EstadoReserva.ENTREGADA);
    }

    @Override
    public void marcarCerrada(UUID id) {
        cambiarEstadoReserva(id, EstadoReserva.ENTREGADA, EstadoReserva.CERRADA);
    }

    private void cambiarEstadoReserva(UUID id, EstadoReserva esperado, EstadoReserva nuevo) {
        Reserva reserva = reservas.findById(id).orElseThrow(() -> new NotFoundException("Reserva no encontrada"));
        if (reserva.getEstado() != esperado) {
            throw new BusinessRuleException("La reserva debe estar " + esperado + " y está " + reserva.getEstado());
        }
        reserva.setEstado(nuevo);
        if (nuevo == EstadoReserva.CERRADA) {
            // Al cerrar, el rango queda libre para nuevas reservas.
            items.findByReservaIds(List.of(id)).forEach(i -> i.setActivo(false));
        }
    }

    /** Si una unidad deja de estar OPERATIVA, sus reservas futuras sin entregar pasan a revisión. */
    @EventListener
    public void alCambiarEstadoDeUnidad(EstadoUnidadCambiado evento) {
        if (evento.nuevo() == EstadoUnidad.OPERATIVA) {
            return;
        }
        items.findPendientesDeUnidad(evento.unidadId(), Instant.now(), EstadoReserva.CONFIRMADA)
                .forEach(i -> i.setRequiereRevision(true));
    }

    /** Un SOLICITANTE solo ve sus reservas; los demás roles, las de su organización (filtradas por tenant). */
    private Reserva buscarVisible(UUID id) {
        UsuarioAutenticado actor = UsuarioAutenticado.actual();
        return reservas.findById(id)
                .filter(r -> actor.rol() != Rol.SOLICITANTE || r.getSolicitanteId().equals(actor.id()))
                .orElseThrow(() -> new NotFoundException("Reserva no encontrada"));
    }

    private static boolean esSolapamiento(DataIntegrityViolationException ex) {
        String mensaje = ex.getMostSpecificCause().getMessage();
        return mensaje != null && mensaje.contains(RESTRICCION_SOLAPAMIENTO);
    }
}
