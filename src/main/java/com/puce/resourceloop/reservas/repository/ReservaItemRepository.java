package com.puce.resourceloop.reservas.repository;

import com.puce.resourceloop.reservas.api.EstadoReserva;
import com.puce.resourceloop.reservas.model.ReservaItem;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Acceso a datos de items de reserva. */
public interface ReservaItemRepository extends JpaRepository<ReservaItem, UUID> {

    @Query("select i from ReservaItem i join fetch i.reserva where i.reserva.id in :reservaIds")
    List<ReservaItem> findByReservaIds(@Param("reservaIds") Collection<UUID> reservaIds);

    /** Items activos de reservas aún sin entregar cuyo rango no ha terminado. */
    @Query("""
            select i from ReservaItem i
            where i.unidadId = :unidadId and i.activo = true and i.fin > :ahora
              and i.reserva.estado = :estado
            """)
    List<ReservaItem> findPendientesDeUnidad(@Param("unidadId") UUID unidadId, @Param("ahora") Instant ahora,
                                             @Param("estado") EstadoReserva estado);
}
