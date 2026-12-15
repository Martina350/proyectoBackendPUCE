package com.puce.resourceloop.auditoria.repository;

import com.puce.resourceloop.auditoria.model.EventoAuditoria;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/** Acceso a datos de eventos de auditoria; Hibernate filtra por tenant automáticamente. */
public interface EventoAuditoriaRepository
        extends JpaRepository<EventoAuditoria, UUID>, JpaSpecificationExecutor<EventoAuditoria> {
}
