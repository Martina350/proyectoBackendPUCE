package com.puce.resourceloop.organizacion.dto;

import com.puce.resourceloop.organizacion.model.Organizacion;
import java.time.Instant;
import java.util.UUID;

/** Organización devuelta por la API. */
public record OrganizacionResponse(UUID id, String codigo, String nombre, Instant createdAt) {

    public static OrganizacionResponse desde(Organizacion o) {
        return new OrganizacionResponse(o.getId(), o.getCodigo(), o.getNombre(), o.getCreatedAt());
    }
}
