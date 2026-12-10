package com.puce.resourceloop.inventario.repository;

import com.puce.resourceloop.inventario.model.TipoEquipo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de tipos de equipo. */
public interface TipoEquipoRepository extends JpaRepository<TipoEquipo, UUID> {

    boolean existsByNombre(String nombre);
}
