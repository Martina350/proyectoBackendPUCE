package com.puce.resourceloop.reservas.dto;

import com.puce.resourceloop.reservas.model.ReservaItem;
import java.util.UUID;

/** Item de reserva devuelto por la API. */
public record ReservaItemResponse(UUID id, UUID unidadId, boolean activo, boolean requiereRevision) {

    public static ReservaItemResponse desde(ReservaItem i) {
        return new ReservaItemResponse(i.getId(), i.getUnidadId(), i.isActivo(), i.isRequiereRevision());
    }
}
