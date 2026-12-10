package com.puce.resourceloop.usuarios.dto;

import com.puce.resourceloop.usuarios.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/** Datos para crear un usuario; organizacionId solo lo usa un SUPERADMIN. */
public record UsuarioRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotNull Rol rol,
        UUID organizacionId) {
}
