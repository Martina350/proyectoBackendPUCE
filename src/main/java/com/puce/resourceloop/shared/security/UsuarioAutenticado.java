package com.puce.resourceloop.shared.security;

import com.puce.resourceloop.usuarios.model.Rol;
import java.util.UUID;
import org.springframework.security.core.context.SecurityContextHolder;

/** Principal de la petición: id de usuario, tenant (nulo para SUPERADMIN) y rol. */
public record UsuarioAutenticado(UUID id, UUID tenantId, Rol rol) {

    /** Devuelve el usuario autenticado de la petición actual. */
    public static UsuarioAutenticado actual() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UsuarioAutenticado usuario) {
            return usuario;
        }
        throw new IllegalStateException("No hay un usuario autenticado en el contexto");
    }
}
