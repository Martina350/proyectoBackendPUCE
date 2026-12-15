package com.puce.resourceloop.prestamos.service;

import com.puce.resourceloop.prestamos.api.DevolucionRegistrada;
import com.puce.resourceloop.prestamos.api.EntregaRegistrada;
import com.puce.resourceloop.prestamos.dto.DevolucionRequest;
import com.puce.resourceloop.prestamos.dto.DevolucionResponse;
import com.puce.resourceloop.prestamos.dto.ItemDevolucionRequest;
import com.puce.resourceloop.prestamos.dto.PrestamoResponse;
import com.puce.resourceloop.prestamos.model.Devolucion;
import com.puce.resourceloop.prestamos.model.DevolucionItem;
import com.puce.resourceloop.prestamos.model.Prestamo;
import com.puce.resourceloop.prestamos.repository.DevolucionItemRepository;
import com.puce.resourceloop.prestamos.repository.DevolucionRepository;
import com.puce.resourceloop.prestamos.repository.PrestamoRepository;
import com.puce.resourceloop.reservas.api.EstadoReserva;
import com.puce.resourceloop.reservas.api.ReservaApi;
import com.puce.resourceloop.reservas.api.ReservaResumen;
import com.puce.resourceloop.shared.error.BusinessRuleException;
import com.puce.resourceloop.shared.error.NotFoundException;
import com.puce.resourceloop.shared.security.UsuarioAutenticado;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Casos de uso de préstamos: entregar reservas y registrar devoluciones parciales o totales. */
@Service
@Transactional
public class PrestamoService {

    private final PrestamoRepository prestamos;
    private final DevolucionRepository devoluciones;
    private final DevolucionItemRepository itemsDevueltos;
    private final ReservaApi reservaApi;
    private final ApplicationEventPublisher eventos;

    public PrestamoService(PrestamoRepository prestamos, DevolucionRepository devoluciones,
                           DevolucionItemRepository itemsDevueltos, ReservaApi reservaApi,
                           ApplicationEventPublisher eventos) {
        this.prestamos = prestamos;
        this.devoluciones = devoluciones;
        this.itemsDevueltos = itemsDevueltos;
        this.reservaApi = reservaApi;
        this.eventos = eventos;
    }

    /** Entrega una reserva CONFIRMADA: crea el préstamo y la pasa a ENTREGADA. */
    @PreAuthorize("hasRole('ENCARGADO')")
    public PrestamoResponse entregar(UUID reservaId) {
        ReservaResumen reserva = reservaApi.obtenerReserva(reservaId);
        reservaApi.marcarEntregada(reservaId);

        UUID encargadoId = UsuarioAutenticado.actual().id();
        Prestamo prestamo = new Prestamo();
        prestamo.setReservaId(reservaId);
        prestamo.setEntregadoPor(encargadoId);
        prestamo.setFechaEntrega(Instant.now());
        prestamo = prestamos.save(prestamo);

        eventos.publishEvent(new EntregaRegistrada(prestamo.getId(), reservaId, encargadoId, reserva.unidadIds(),
                prestamo.getFechaEntrega()));
        return PrestamoResponse.desde(prestamo, reserva.unidadIds());
    }

    /** Registra la devolución de algunos o todos los items; cierra la reserva cuando ya volvieron todos. */
    @PreAuthorize("hasRole('ENCARGADO')")
    public DevolucionResponse devolver(UUID prestamoId, DevolucionRequest request) {
        Prestamo prestamo = prestamos.findById(prestamoId)
                .orElseThrow(() -> new NotFoundException("Préstamo no encontrado"));
        ReservaResumen reserva = reservaApi.obtenerReserva(prestamo.getReservaId());

        Set<UUID> devueltos = itemsDevueltos.findByPrestamoId(prestamoId).stream()
                .map(DevolucionItem::getUnidadId).collect(Collectors.toCollection(HashSet::new));
        Set<UUID> delPrestamo = new HashSet<>(reserva.unidadIds());
        Set<UUID> enEstaPeticion = new HashSet<>();
        for (ItemDevolucionRequest item : request.items()) {
            if (!delPrestamo.contains(item.unidadId())) {
                throw new BusinessRuleException("La unidad " + item.unidadId() + " no pertenece al préstamo");
            }
            if (devueltos.contains(item.unidadId()) || !enEstaPeticion.add(item.unidadId())) {
                throw new BusinessRuleException("La unidad " + item.unidadId() + " ya fue devuelta");
            }
        }

        UUID encargadoId = UsuarioAutenticado.actual().id();
        Devolucion devolucion = new Devolucion();
        devolucion.setPrestamoId(prestamoId);
        devolucion.setRegistradaPor(encargadoId);
        devolucion.setFechaDevolucion(Instant.now());
        devolucion = devoluciones.saveAndFlush(devolucion);

        UUID devolucionId = devolucion.getId();
        List<DevolucionItem> nuevos = request.items().stream().map(i -> {
            DevolucionItem item = new DevolucionItem();
            item.setDevolucionId(devolucionId);
            item.setPrestamoId(prestamoId);
            item.setUnidadId(i.unidadId());
            item.setCondicion(i.condicion());
            item.setObservacion(i.observacion());
            return item;
        }).toList();
        try {
            nuevos = itemsDevueltos.saveAllAndFlush(nuevos);
        } catch (DataIntegrityViolationException ex) {
            // Otra petición concurrente devolvió el mismo item: la restricción única lo impide.
            throw new BusinessRuleException("Alguna unidad ya fue devuelta");
        }

        devueltos.addAll(enEstaPeticion);
        boolean completa = devueltos.containsAll(delPrestamo);
        if (completa) {
            reservaApi.marcarCerrada(reserva.id());
        }
        eventos.publishEvent(new DevolucionRegistrada(devolucionId, prestamoId, reserva.id(), encargadoId,
                request.items().stream().map(ItemDevolucionRequest::unidadId).toList(), completa));
        return DevolucionResponse.desde(devolucion, reserva.id(), nuevos, completa);
    }
}
