package com.puce.resourceloop.inventario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/** Datos para registrar una unidad; nace OPERATIVA. */
public record UnidadEquipoRequest(
        @NotBlank @Size(max = 50) String codigo,
        @NotNull UUID tipoEquipoId,
        @NotNull UUID sedeId) {
}
