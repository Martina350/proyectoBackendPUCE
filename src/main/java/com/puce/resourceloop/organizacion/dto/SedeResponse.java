package com.puce.resourceloop.organizacion.dto;

import com.puce.resourceloop.organizacion.model.Sede;
import java.util.UUID;

/** Sede devuelta por la API. */
public record SedeResponse(UUID id, String nombre) {

    public static SedeResponse desde(Sede s) {
        return new SedeResponse(s.getId(), s.getNombre());
    }
}
