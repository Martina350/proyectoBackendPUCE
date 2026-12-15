package com.puce.resourceloop.incidencias.service;

import com.puce.resourceloop.incidencias.api.IncidenciaRegistrada;
import com.puce.resourceloop.incidencias.dto.IncidenciaRequest;
import com.puce.resourceloop.incidencias.dto.IncidenciaResponse;
import com.puce.resourceloop.incidencias.model.Incidencia;
import com.puce.resourceloop.incidencias.repository.IncidenciaRepository;
import com.puce.resourceloop.inventario.api.EstadoUnidad;
import com.puce.resourceloop.inventario.api.InventarioApi;
import com.puce.resourceloop.shared.security.UsuarioAutenticado;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Casos de uso de incidencias: registrar un daño y sacar la unidad de circulación. */
@Service
@Transactional
public class IncidenciaService {

    private final IncidenciaRepository incidencias;
    private final InventarioApi inventario;
    private final ApplicationEventPublisher eventos;

    public IncidenciaService(IncidenciaRepository incidencias, InventarioApi inventario,
                             ApplicationEventPublisher eventos) {
        this.incidencias = incidencias;
        this.inventario = inventario;
        this.eventos = eventos;
    }

    /**
     * Registra la incidencia y pasa la unidad a MANTENIMIENTO; reservas marca como requiereRevision
     * las reservas futuras al escuchar el cambio de estado de la unidad.
     */
    @PreAuthorize("hasRole('ENCARGADO')")
    public IncidenciaResponse registrar(IncidenciaRequest request) {
        inventario.obtenerUnidad(request.unidadId());
        inventario.cambiarEstado(request.unidadId(), EstadoUnidad.MANTENIMIENTO);

        Incidencia incidencia = new Incidencia();
        incidencia.setUnidadId(request.unidadId());
        incidencia.setDescripcion(request.descripcion());
        incidencia.setRegistradaPor(UsuarioAutenticado.actual().id());
        incidencia = incidencias.save(incidencia);

        eventos.publishEvent(new IncidenciaRegistrada(incidencia.getId(), incidencia.getUnidadId(),
                incidencia.getRegistradaPor(), incidencia.getDescripcion()));
        return IncidenciaResponse.desde(incidencia);
    }
}