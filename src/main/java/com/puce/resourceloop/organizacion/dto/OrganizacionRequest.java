package com.puce.resourceloop.organizacion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos para crear una organización. */
public record OrganizacionRequest(
        @NotBlank @Size(max = 30) @Pattern(regexp = "[a-z0-9-]+", message = "solo minúsculas, números y guiones") String codigo,
        @NotBlank @Size(max = 150) String nombre) {
}
