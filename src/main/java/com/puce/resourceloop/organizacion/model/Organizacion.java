package com.puce.resourceloop.organizacion.model;

import com.puce.resourceloop.shared.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Organización: es el tenant. Se identifica al iniciar sesión por su código único. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "organizacion")
public class Organizacion extends BaseEntity {

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String nombre;
}
