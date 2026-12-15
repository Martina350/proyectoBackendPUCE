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

/** Devolución, total o parcial, de los items de un préstamo. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "devolucion")
public class Devolucion extends TenantEntity {

    @Column(name = "prestamo_id", nullable = false, updatable = false)
    private UUID prestamoId;

    @Column(name = "registrada_por", nullable = false, updatable = false)
    private UUID registradaPor;

    @Column(name = "fecha_devolucion", nullable = false)
    private Instant fechaDevolucion;
}