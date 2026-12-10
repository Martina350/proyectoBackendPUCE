package com.puce.resourceloop.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

/** Credenciales de acceso; sin código de organización inicia sesión un SUPERADMIN. */
public record LoginRequest(String codigoOrganizacion, @NotBlank String email, @NotBlank String password) {
}
