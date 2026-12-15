package com.puce.resourceloop.incidencias.api;

import java.util.UUID;

/** Evento: se registró una incidencia sobre una unidad. */
public record IncidenciaRegistrada(UUID incidenciaId, UUID unidadId, UUID registradaPor, String descripcion) {
}