package com.puce.resourceloop.inventario.api;

import java.util.UUID;

/** Vista de una unidad para otros módulos. */
public record UnidadResumen(UUID id, String codigo, UUID tipoEquipoId, UUID sedeId, EstadoUnidad estado) {
}
