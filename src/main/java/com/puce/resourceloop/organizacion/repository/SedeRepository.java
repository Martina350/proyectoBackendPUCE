package com.puce.resourceloop.organizacion.repository;

import com.puce.resourceloop.organizacion.model.Sede;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de sedes; Hibernate filtra por tenant automáticamente. */
public interface SedeRepository extends JpaRepository<Sede, UUID> {

    boolean existsByNombre(String nombre);
}
