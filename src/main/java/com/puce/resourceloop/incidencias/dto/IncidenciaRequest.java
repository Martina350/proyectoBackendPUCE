package com.puce.resourceloop.incidencias.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/** Datos para registrar una incidencia. */
public record IncidenciaRequest(@NotNull UUID unidadId, @NotBlank @Size(max = 1000) String descripcion) {
}