package com.puce.resourceloop.inventario.model;

import com.puce.resourceloop.inventario.api.EstadoUnidad;
import com.puce.resourceloop.shared.model.TenantEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Unidad física de un tipo de equipo, con código propio y estado. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "unidad_equipo")
public class UnidadEquipo extends TenantEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tipo_equipo_id", nullable = false)
    private TipoEquipo tipoEquipo;

    @Column(name = "sede_id", nullable = false)
    private UUID sedeId;

    @Column(nullable = false, length = 50)
    private String codigo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoUnidad estado;
}
