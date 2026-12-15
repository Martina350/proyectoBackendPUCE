package com.puce.resourceloop.auditoria.service;

import com.puce.resourceloop.auditoria.dto.EventoAuditoriaResponse;
import com.puce.resourceloop.auditoria.model.EventoAuditoria;
import com.puce.resourceloop.auditoria.repository.EventoAuditoriaRepository;
import com.puce.resourceloop.shared.security.UsuarioAutenticado;
import jakarta.persistence.criteria.Predicate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Casos de uso de auditoria: registrar eventos (en la transacción del emisor) y consultarlos. */
@Service
@Transactional
public class AuditoriaService {

    private final EventoAuditoriaRepository eventos;

    public AuditoriaService(EventoAuditoriaRepository eventos) {
        this.eventos = eventos;
    }

    /** Guarda un evento con el actor del contexto de seguridad; se une a la transacción en curso. */
    public void registrar(String accion, String entidad, UUID entidadId, String detalle) {
        eventos.save(new EventoAuditoria(actorActual(), accion, entidad, entidadId, detalle));
    }

    @PreAuthorize("hasRole('ADMIN_ORG')")
    @Transactional(readOnly = true)
    public Page<EventoAuditoriaResponse> listar(String entidad, Instant desde, Instant hasta, Pageable pageable) {
        Specification<EventoAuditoria> filtro = (raiz, consulta, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            if (entidad != null && !entidad.isBlank()) {
                condiciones.add(cb.equal(raiz.get("entidad"), entidad));
            }
            if (desde != null) {
                condiciones.add(cb.greaterThanOrEqualTo(raiz.get("fecha"), desde));
            }
            if (hasta != null) {
                condiciones.add(cb.lessThanOrEqualTo(raiz.get("fecha"), hasta));
            }
            return cb.and(condiciones.toArray(Predicate[]::new));
        };
        return eventos.findAll(filtro, pageable).map(EventoAuditoriaResponse::desde);
    }

    private static UUID actorActual() {
        try {
            return UsuarioAutenticado.actual().id();
        } catch (IllegalStateException sinUsuario) {
            return null;
        }
    }
}
