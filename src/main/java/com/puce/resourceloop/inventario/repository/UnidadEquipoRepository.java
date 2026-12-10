package com.puce.resourceloop.inventario.repository;

import com.puce.resourceloop.inventario.api.EstadoUnidad;
import com.puce.resourceloop.inventario.model.UnidadEquipo;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de unidades de equipo. */
public interface UnidadEquipoRepository extends JpaRepository<UnidadEquipo, UUID> {

    boolean existsByCodigo(String codigo);

    Page<UnidadEquipo> findByEstado(EstadoUnidad estado, Pageable pageable);

    Page<UnidadEquipo> findByEstadoAndSedeId(EstadoUnidad estado, UUID sedeId, Pageable pageable);
}
