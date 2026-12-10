package com.puce.resourceloop.inventario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos para crear un tipo de equipo. */
public record TipoEquipoRequest(@NotBlank @Size(max = 150) String nombre) {
}
