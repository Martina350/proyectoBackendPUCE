package com.puce.resourceloop.prestamos.repository;

import com.puce.resourceloop.prestamos.model.Devolucion;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de devoluciones. */
public interface DevolucionRepository extends JpaRepository<Devolucion, UUID> {
}