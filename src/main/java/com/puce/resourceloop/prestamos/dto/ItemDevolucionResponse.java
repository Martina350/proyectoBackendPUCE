package com.puce.resourceloop.prestamos.dto;

import com.puce.resourceloop.prestamos.api.CondicionItem;
import com.puce.resourceloop.prestamos.model.DevolucionItem;
import java.util.UUID;

/** Item devuelto devuelto por la API. */
public record ItemDevolucionResponse(UUID unidadId, CondicionItem condicion, String observacion) {

    public static ItemDevolucionResponse desde(DevolucionItem i) {
        return new ItemDevolucionResponse(i.getUnidadId(), i.getCondicion(), i.getObservacion());
    }
}