package com.puce.resourceloop.prestamos.api;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Evento: se entregó una reserva y nació un préstamo. */
public record EntregaRegistrada(UUID prestamoId, UUID reservaId, UUID entregadoPor, List<UUID> unidadIds,
                                Instant fecha) {
}