package com.puce.resourceloop.organizacion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos para crear una sede. */
public record SedeRequest(@NotBlank @Size(max = 150) String nombre) {
}
