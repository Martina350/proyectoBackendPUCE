package com.puce.resourceloop.incidencias.repository;

import com.puce.resourceloop.incidencias.model.Incidencia;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de incidencias; Hibernate filtra por tenant automáticamente. */
public interface IncidenciaRepository extends JpaRepository<Incidencia, UUID> {
}