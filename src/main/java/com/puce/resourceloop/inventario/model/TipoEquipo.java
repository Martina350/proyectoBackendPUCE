package com.puce.resourceloop.inventario.model;

import com.puce.resourceloop.shared.model.TenantEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Tipo de equipo (cámara, osciloscopio, laptop...). */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "tipo_equipo")
public class TipoEquipo extends TenantEntity {

    @Column(nullable = false, length = 150)
    private String nombre;
}
