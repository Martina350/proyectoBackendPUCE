package com.puce.resourceloop.auditoria.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.TenantId;
import org.hibernate.annotations.UuidGenerator;

/** Registro inmutable de una operación: quién hizo qué sobre qué entidad y cuándo. */
@Getter
@NoArgsConstructor
@Immutable
@Entity
@Table(name = "evento_auditoria")
public class EventoAuditoria {

    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @TenantId
    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(name = "actor_id", updatable = false)
    private UUID actorId;

    @Column(nullable = false, updatable = false, length = 50)
    private String accion;

    @Column(nullable = false, updatable = false, length = 50)
    private String entidad;

    @Column(name = "entidad_id", nullable = false, updatable = false)
    private UUID entidadId;

    @Column(updatable = false, length = 1000)
    private String detalle;

    @Column(nullable = false, updatable = false)
    private Instant fecha;

    /** Crea el evento; el tenant lo asigna Hibernate y la fecha es el instante actual. */
    public EventoAuditoria(UUID actorId, String accion, String entidad, UUID entidadId, String detalle) {
        this.actorId = actorId;
        this.accion = accion;
        this.entidad = entidad;
        this.entidadId = entidadId;
        this.detalle = detalle;
        this.fecha = Instant.now();
    }
}
