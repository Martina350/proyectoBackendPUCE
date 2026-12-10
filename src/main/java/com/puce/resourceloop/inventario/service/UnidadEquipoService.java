package com.puce.resourceloop.inventario.service;

import com.puce.resourceloop.inventario.api.EstadoUnidad;
import com.puce.resourceloop.inventario.api.EstadoUnidadCambiado;
import com.puce.resourceloop.inventario.api.InventarioApi;
import com.puce.resourceloop.inventario.api.UnidadResumen;
import com.puce.resourceloop.inventario.dto.CambioEstadoRequest;
import com.puce.resourceloop.inventario.dto.UnidadEquipoRequest;
import com.puce.resourceloop.inventario.dto.UnidadEquipoResponse;
import com.puce.resourceloop.inventario.model.UnidadEquipo;
import com.puce.resourceloop.inventario.repository.TipoEquipoRepository;
import com.puce.resourceloop.inventario.repository.UnidadEquipoRepository;
import com.puce.resourceloop.organizacion.api.OrganizacionApi;
import com.puce.resourceloop.shared.error.BusinessRuleException;
import com.puce.resourceloop.shared.error.ConflictException;
import com.puce.resourceloop.shared.error.NotFoundException;
import java.time.Instant;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Casos de uso de unidades de equipo y su máquina de estados. */
@Service
@Transactional
public class UnidadEquipoService implements InventarioApi {

    private final UnidadEquipoRepository unidades;
    private final TipoEquipoRepository tipos;
    private final OrganizacionApi organizaciones;
    private final ApplicationEventPublisher eventos;

    public UnidadEquipoService(UnidadEquipoRepository unidades, TipoEquipoRepository tipos,
                               OrganizacionApi organizaciones, ApplicationEventPublisher eventos) {
        this.unidades = unidades;
        this.tipos = tipos;
        this.organizaciones = organizaciones;
        this.eventos = eventos;
    }

    @PreAuthorize("hasRole('ENCARGADO')")
    @Transactional(readOnly = true)
    public Page<UnidadEquipoResponse> listar(Pageable pageable) {
        return unidades.findAll(pageable).map(UnidadEquipoResponse::desde);
    }

    @PreAuthorize("hasRole('ENCARGADO')")
    public UnidadEquipoResponse crear(UnidadEquipoRequest request) {
        var tipo = tipos.findById(request.tipoEquipoId())
                .orElseThrow(() -> new NotFoundException("Tipo de equipo no encontrado"));
        if (!organizaciones.existeSede(request.sedeId())) {
            throw new NotFoundException("Sede no encontrada");
        }
        if (unidades.existsByCodigo(request.codigo())) {
            throw new ConflictException("Ya existe una unidad con el código " + request.codigo());
        }
        UnidadEquipo unidad = new UnidadEquipo();
        unidad.setTipoEquipo(tipo);
        unidad.setSedeId(request.sedeId());
        unidad.setCodigo(request.codigo());
        unidad.setEstado(EstadoUnidad.OPERATIVA);
        return UnidadEquipoResponse.desde(unidades.save(unidad));
    }

    @PreAuthorize("hasRole('ENCARGADO')")
    public UnidadEquipoResponse cambiarEstado(UUID id, CambioEstadoRequest request) {
        return UnidadEquipoResponse.desde(aplicarEstado(id, request.estado()));
    }

    /** Devuelve las unidades OPERATIVA sin reserva activa que se cruce con [desde, hasta). */
    @PreAuthorize("hasRole('SOLICITANTE')")
    @Transactional(readOnly = true)
    public Page<UnidadEquipoResponse> buscarDisponibles(Instant desde, Instant hasta, UUID sedeId, Pageable pageable) {
        if (!hasta.isAfter(desde)) {
            throw new BusinessRuleException("hasta debe ser posterior a desde");
        }
        Page<UnidadEquipo> pagina = sedeId == null
                ? unidades.findLibres(EstadoUnidad.OPERATIVA, desde, hasta, pageable)
                : unidades.findLibresEnSede(EstadoUnidad.OPERATIVA, sedeId, desde, hasta, pageable);
        return pagina.map(UnidadEquipoResponse::desde);
    }

    @Override
    @Transactional(readOnly = true)
    public UnidadResumen obtenerUnidad(UUID id) {
        UnidadEquipo u = buscar(id);
        return new UnidadResumen(u.getId(), u.getCodigo(), u.getTipoEquipo().getId(), u.getSedeId(), u.getEstado());
    }

    @Override
    public void cambiarEstado(UUID id, EstadoUnidad estado) {
        aplicarEstado(id, estado);
    }

    private UnidadEquipo aplicarEstado(UUID id, EstadoUnidad nuevo) {
        UnidadEquipo unidad = buscar(id);
        EstadoUnidad anterior = unidad.getEstado();
        if (anterior == nuevo) {
            return unidad;
        }
        if (anterior == EstadoUnidad.RETIRADA) {
            throw new BusinessRuleException("La unidad " + unidad.getCodigo() + " está RETIRADA y no puede cambiar de estado");
        }
        unidad.setEstado(nuevo);
        eventos.publishEvent(new EstadoUnidadCambiado(unidad.getId(), unidad.getCodigo(), anterior, nuevo));
        return unidad;
    }

    private UnidadEquipo buscar(UUID id) {
        return unidades.findById(id).orElseThrow(() -> new NotFoundException("Unidad no encontrada"));
    }
}
