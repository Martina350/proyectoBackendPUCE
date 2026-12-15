package com.puce.resourceloop.prestamos.dto;

import com.puce.resourceloop.prestamos.model.Devolucion;
import com.puce.resourceloop.prestamos.model.DevolucionItem;
import com.puce.resourceloop.reservas.api.EstadoReserva;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Devolución devuelta por la API, con el estado en que quedó la reserva. */
public record DevolucionResponse(UUID id, UUID prestamoId, UUID reservaId, Instant fechaDevolucion,
                                 List<ItemDevolucionResponse> items, EstadoReserva estadoReserva) {

    public static DevolucionResponse desde(Devolucion d, UUID reservaId, List<DevolucionItem> items,
                                           boolean completa) {
        return new DevolucionResponse(d.getId(), d.getPrestamoId(), reservaId, d.getFechaDevolucion(),
                items.stream().map(ItemDevolucionResponse::desde).toList(),
                completa ? EstadoReserva.CERRADA : EstadoReserva.ENTREGADA);
    }
}