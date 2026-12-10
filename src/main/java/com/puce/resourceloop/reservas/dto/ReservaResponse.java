package com.puce.resourceloop.reservas.dto;

import com.puce.resourceloop.reservas.api.EstadoReserva;
import com.puce.resourceloop.reservas.model.Reserva;
import com.puce.resourceloop.reservas.model.ReservaItem;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Reserva con sus items, devuelta por la API. */
public record ReservaResponse(UUID id, UUID solicitanteId, EstadoReserva estado, Instant inicio, Instant fin,
                              List<ReservaItemResponse> items) {

    public static ReservaResponse desde(Reserva r, List<ReservaItem> items) {
        return new ReservaResponse(r.getId(), r.getSolicitanteId(), r.getEstado(), r.getInicio(), r.getFin(),
                items.stream().map(ReservaItemResponse::desde).toList());
    }
}
