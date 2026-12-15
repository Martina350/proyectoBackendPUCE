package com.puce.resourceloop.prestamos.model;

import com.puce.resourceloop.prestamos.api.CondicionItem;
import com.puce.resourceloop.shared.model.TenantEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Una unidad devuelta dentro de una devolución, con su condición. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "devolucion_item")
public class DevolucionItem extends TenantEntity {

    @Column(name = "devolucion_id", nullable = false, updatable = false)
    private UUID devolucionId;

    @Column(name = "prestamo_id", nullable = false, updatable = false)
    private UUID prestamoId;

    @Column(name = "unidad_id", nullable = false, updatable = false)
    private UUID unidadId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CondicionItem condicion;

    @Column(length = 500)
    private String observacion;
}