package com.puce.resourceloop.inventario.dto;

import com.puce.resourceloop.inventario.api.EstadoUnidad;
import jakarta.validation.constraints.NotNull;

/** Nuevo estado de una unidad. */
public record CambioEstadoRequest(@NotNull EstadoUnidad estado) {
}
