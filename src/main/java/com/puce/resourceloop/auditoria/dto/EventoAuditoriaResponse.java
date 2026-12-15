package com.puce.resourceloop.auditoria.dto;

import com.puce.resourceloop.auditoria.model.EventoAuditoria;
import java.time.Instant;
import java.util.UUID;

/** Evento de auditoria devuelto por la API. */
public record EventoAuditoriaResponse(UUID id, UUID actorId, String accion, String entidad, UUID entidadId,
                                      String detalle, Instant fecha) {

    public static EventoAuditoriaResponse desde(EventoAuditoria e) {
        return new EventoAuditoriaResponse(e.getId(), e.getActorId(), e.getAccion(), e.getEntidad(),
                e.getEntidadId(), e.getDetalle(), e.getFecha());
    }
}
