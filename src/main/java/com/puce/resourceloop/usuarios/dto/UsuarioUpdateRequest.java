package com.puce.resourceloop.usuarios.dto;

import com.puce.resourceloop.usuarios.model.Rol;
import jakarta.validation.constraints.Size;

/** Cambios parciales de un usuario: los campos nulos no se tocan. */
public record UsuarioUpdateRequest(Rol rol, @Size(min = 8, max = 72) String password) {
}
