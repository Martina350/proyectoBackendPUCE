package com.puce.resourceloop.prestamos.api;

import java.util.List;
import java.util.UUID;

/** Evento: se registró una devolución; completa es true cuando ya volvieron todos los items. */
public record DevolucionRegistrada(UUID devolucionId, UUID prestamoId, UUID reservaId, UUID registradaPor,
                                   List<UUID> unidadIds, boolean completa) {
}