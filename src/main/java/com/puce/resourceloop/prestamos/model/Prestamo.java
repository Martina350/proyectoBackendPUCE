package com.puce.resourceloop.prestamos.model;

import com.puce.resourceloop.shared.model.TenantEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Entrega de una reserva al solicitante. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "prestamo")
public class Prestamo extends TenantEntity {

    @Column(name = "reserva_id", nullable = false, updatable = false)
    private UUID reservaId;

    @Column(name = "entregado_por", nullable = false, updatable = false)
    private UUID entregadoPor;

    @Column(name = "fecha_entrega", nullable = false)
    private Instant fechaEntrega;
}