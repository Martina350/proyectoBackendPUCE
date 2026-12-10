package com.puce.resourceloop.reservas.model;

import com.puce.resourceloop.reservas.api.EstadoReserva;
import com.puce.resourceloop.shared.model.TenantEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Reserva de uno o varios equipos para un rango de tiempo. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "reserva")
public class Reserva extends TenantEntity {

    @Column(name = "solicitante_id", nullable = false)
    private UUID solicitanteId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoReserva estado;

    @Column(nullable = false)
    private Instant inicio;

    @Column(nullable = false)
    private Instant fin;
}
