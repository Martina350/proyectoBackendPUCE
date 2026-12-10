package com.puce.resourceloop.inventario.repository;

import com.puce.resourceloop.inventario.api.EstadoUnidad;
import com.puce.resourceloop.inventario.model.UnidadEquipo;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Acceso a datos de unidades de equipo. */
public interface UnidadEquipoRepository extends JpaRepository<UnidadEquipo, UUID> {

    boolean existsByCodigo(String codigo);

    /**
     * Unidades en el estado dado sin un item activo que se cruce con [desde, hasta).
     * Referencia la entidad ReservaItem solo por nombre, para no importar el modelo de reservas.
     */
    @Query("""
            select u from UnidadEquipo u
            where u.estado = :estado
              and not exists (select 1 from ReservaItem ri
                              where ri.unidadId = u.id and ri.activo = true
                                and ri.inicio < :hasta and ri.fin > :desde)
            """)
    Page<UnidadEquipo> findLibres(@Param("estado") EstadoUnidad estado, @Param("desde") Instant desde,
                                  @Param("hasta") Instant hasta, Pageable pageable);

    @Query("""
            select u from UnidadEquipo u
            where u.estado = :estado and u.sedeId = :sedeId
              and not exists (select 1 from ReservaItem ri
                              where ri.unidadId = u.id and ri.activo = true
                                and ri.inicio < :hasta and ri.fin > :desde)
            """)
    Page<UnidadEquipo> findLibresEnSede(@Param("estado") EstadoUnidad estado, @Param("sedeId") UUID sedeId,
                                        @Param("desde") Instant desde, @Param("hasta") Instant hasta, Pageable pageable);
}
