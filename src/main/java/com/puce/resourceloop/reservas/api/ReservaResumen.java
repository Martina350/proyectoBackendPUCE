package com.puce.resourceloop.reservas.api;

import java.util.List;
import java.util.UUID;

/** Vista de una reserva para otros módulos. */
public record ReservaResumen(UUID id, UUID solicitanteId, EstadoReserva estado, List<UUID> unidadIds) {
}
