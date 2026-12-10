package com.puce.resourceloop.inventario.dto;

import com.puce.resourceloop.inventario.api.EstadoUnidad;
import com.puce.resourceloop.inventario.model.UnidadEquipo;
import java.util.UUID;

/** Unidad de equipo devuelta por la API. */
public record UnidadEquipoResponse(UUID id, String codigo, UUID tipoEquipoId, String tipoEquipoNombre,
                                   UUID sedeId, EstadoUnidad estado) {

    public static UnidadEquipoResponse desde(UnidadEquipo u) {
        return new UnidadEquipoResponse(u.getId(), u.getCodigo(), u.getTipoEquipo().getId(),
                u.getTipoEquipo().getNombre(), u.getSedeId(), u.getEstado());
    }
}
