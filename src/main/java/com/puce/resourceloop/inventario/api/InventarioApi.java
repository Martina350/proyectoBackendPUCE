package com.puce.resourceloop.inventario.api;

import java.util.UUID;

/** Interfaz pública del módulo inventario. */
public interface InventarioApi {

    /** Devuelve la unidad de la organización actual; lanza NotFoundException si no existe. */
    UnidadResumen obtenerUnidad(UUID id);

    /** Cambia el estado validando la transición y publica EstadoUnidadCambiado. */
    void cambiarEstado(UUID id, EstadoUnidad estado);
}
