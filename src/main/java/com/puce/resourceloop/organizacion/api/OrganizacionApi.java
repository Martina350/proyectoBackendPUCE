package com.puce.resourceloop.organizacion.api;

import java.util.Optional;
import java.util.UUID;

/** Interfaz pública del módulo organizacion. */
public interface OrganizacionApi {

    /** Indica si existe una organización con ese id. */
    boolean existe(UUID id);

    /** Busca el id de una organización por su código de inicio de sesión. */
    Optional<UUID> buscarIdPorCodigo(String codigo);
}
