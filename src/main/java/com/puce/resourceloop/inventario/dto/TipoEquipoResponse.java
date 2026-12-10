package com.puce.resourceloop.inventario.dto;

import com.puce.resourceloop.inventario.model.TipoEquipo;
import java.util.UUID;

/** Tipo de equipo devuelto por la API. */
public record TipoEquipoResponse(UUID id, String nombre) {

    public static TipoEquipoResponse desde(TipoEquipo t) {
        return new TipoEquipoResponse(t.getId(), t.getNombre());
    }
}
