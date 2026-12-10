package com.puce.resourceloop.reservas.api;

import java.util.List;
import java.util.UUID;

/** Evento: se canceló una reserva y quedó libre su rango. */
public record ReservaCancelada(UUID reservaId, UUID solicitanteId, List<UUID> unidadIds) {
}
