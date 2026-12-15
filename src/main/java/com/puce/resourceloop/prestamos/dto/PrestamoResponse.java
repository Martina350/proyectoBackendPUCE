package com.puce.resourceloop.prestamos.dto;

import com.puce.resourceloop.prestamos.model.Prestamo;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Préstamo devuelto por la API. */
public record PrestamoResponse(UUID id, UUID reservaId, UUID entregadoPor, Instant fechaEntrega,
                               List<UUID> unidadIds) {

    public static PrestamoResponse desde(Prestamo p, List<UUID> unidadIds) {
        return new PrestamoResponse(p.getId(), p.getReservaId(), p.getEntregadoPor(), p.getFechaEntrega(), unidadIds);
    }
}