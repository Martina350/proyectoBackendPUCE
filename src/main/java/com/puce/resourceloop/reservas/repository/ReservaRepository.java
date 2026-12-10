package com.puce.resourceloop.reservas.repository;

import com.puce.resourceloop.reservas.model.Reserva;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de reservas; Hibernate filtra por tenant automáticamente. */
public interface ReservaRepository extends JpaRepository<Reserva, UUID> {

    Page<Reserva> findBySolicitanteId(UUID solicitanteId, Pageable pageable);
}
