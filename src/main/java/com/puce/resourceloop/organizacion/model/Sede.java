package com.puce.resourceloop.organizacion.model;

import com.puce.resourceloop.shared.model.TenantEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Sede física de una organización. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "sede")
public class Sede extends TenantEntity {

    @Column(nullable = false, length = 150)
    private String nombre;
}
