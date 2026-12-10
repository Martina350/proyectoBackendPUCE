package com.puce.resourceloop.usuarios.api;

/** Interfaz pública del módulo usuarios. */
public interface UsuariosApi {

    /** Crea el SUPERADMIN con ese email si todavía no existe (idempotente). */
    void asegurarSuperAdmin(String email, String password);
}
