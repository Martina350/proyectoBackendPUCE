package com.puce.resourceloop.incidencias.dto;

import com.puce.resourceloop.incidencias.model.Incidencia;
import java.time.Instant;
import java.util.UUID;

/** Incidencia devuelta por la API. */
public record IncidenciaResponse(UUID id, UUID unidadId, String descripcion, UUID registradaPor, Instant createdAt) {

    public static IncidenciaResponse desde(Incidencia i) {
        return new IncidenciaResponse(i.getId(), i.getUnidadId(), i.getDescripcion(), i.getRegistradaPor(),
                i.getCreatedAt());
    }
}