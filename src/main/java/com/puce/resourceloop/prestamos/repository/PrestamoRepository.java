package com.puce.resourceloop.prestamos.repository;

import com.puce.resourceloop.prestamos.model.Prestamo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de préstamos; Hibernate filtra por tenant automáticamente. */
public interface PrestamoRepository extends JpaRepository<Prestamo, UUID> {
}