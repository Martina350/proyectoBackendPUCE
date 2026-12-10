package com.puce.resourceloop.organizacion.repository;

import com.puce.resourceloop.organizacion.model.Organizacion;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de organizaciones. */
public interface OrganizacionRepository extends JpaRepository<Organizacion, UUID> {

    Optional<Organizacion> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);
}
