package com.puce.resourceloop.inventario.api;

import java.util.UUID;

/** Evento: una unidad cambió de estado. */
public record EstadoUnidadCambiado(UUID unidadId, String codigo, EstadoUnidad anterior, EstadoUnidad nuevo) {
}
