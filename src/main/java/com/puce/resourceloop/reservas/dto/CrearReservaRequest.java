package com.puce.resourceloop.reservas.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Datos para reservar una o varias unidades en un rango [inicio, fin). */
public record CrearReservaRequest(
        @NotEmpty List<@NotNull UUID> unidadIds,
        @NotNull Instant inicio,
        @NotNull Instant fin) {
}
