package com.puce.resourceloop.prestamos.repository;

import com.puce.resourceloop.prestamos.model.DevolucionItem;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de items devueltos. */
public interface DevolucionItemRepository extends JpaRepository<DevolucionItem, UUID> {

    List<DevolucionItem> findByPrestamoId(UUID prestamoId);

    List<DevolucionItem> findByDevolucionId(UUID devolucionId);
}