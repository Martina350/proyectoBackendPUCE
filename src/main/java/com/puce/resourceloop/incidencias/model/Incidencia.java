package com.puce.resourceloop.incidencias.model;

import com.puce.resourceloop.shared.model.TenantEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Daño o problema registrado sobre una unidad de equipo. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "incidencia")
public class Incidencia extends TenantEntity {

    @Column(name = "unidad_id", nullable = false, updatable = false)
    private UUID unidadId;

    @Column(nullable = false, length = 1000)
    private String descripcion;

    @Column(name = "registrada_por", nullable = false, updatable = false)
    private UUID registradaPor;
}