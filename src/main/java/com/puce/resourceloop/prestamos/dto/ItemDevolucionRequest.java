package com.puce.resourceloop.prestamos.dto;

import com.puce.resourceloop.prestamos.api.CondicionItem;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/** Una unidad que vuelve y su condición. */
public record ItemDevolucionRequest(@NotNull UUID unidadId, @NotNull CondicionItem condicion,
                                    @Size(max = 500) String observacion) {
}