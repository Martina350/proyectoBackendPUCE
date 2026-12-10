package com.puce.resourceloop.usuarios.dto;

import com.puce.resourceloop.usuarios.model.Rol;
import com.puce.resourceloop.usuarios.model.Usuario;
import java.util.UUID;

/** Usuario devuelto por la API, sin el hash de la contraseña. */
public record UsuarioResponse(UUID id, UUID organizacionId, String email, Rol rol) {

    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getOrganizacionId(), u.getEmail(), u.getRol());
    }
}
