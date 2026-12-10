package com.puce.resourceloop.reservas.model;

import com.puce.resourceloop.shared.model.TenantEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Una unidad dentro de una reserva; sobre él recae la restricción EXCLUDE de PostgreSQL. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "reserva_item")
public class ReservaItem extends TenantEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reserva_id", nullable = false)
    private Reserva reserva;

    @Column(name = "unidad_id", nullable = false)
    private UUID unidadId;

    @Column(nullable = false)
    private Instant inicio;

    @Column(nullable = false)
    private Instant fin;

    /** Solo los items activos ocupan el rango; al cancelar pasan a false. */
    @Column(nullable = false)
    private boolean activo;

    @Column(name = "requiere_revision", nullable = false)
    private boolean requiereRevision;
}
