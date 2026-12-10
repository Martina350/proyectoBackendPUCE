package com.puce.resourceloop.reservas.api;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Evento: se creó una reserva. */
public record ReservaCreada(UUID reservaId, UUID solicitanteId, List<UUID> unidadIds, Instant inicio, Instant fin) {
}
