package com.puce.resourceloop.reservas.api;

import java.util.UUID;

/** Interfaz pública del módulo reservas. */
public interface ReservaApi {

    /** Devuelve la reserva de la organización actual; lanza NotFoundException si no existe. */
    ReservaResumen obtenerReserva(UUID id);
}
