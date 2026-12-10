package com.puce.resourceloop.inventario.service;

import com.puce.resourceloop.inventario.dto.TipoEquipoRequest;
import com.puce.resourceloop.inventario.dto.TipoEquipoResponse;
import com.puce.resourceloop.inventario.model.TipoEquipo;
import com.puce.resourceloop.inventario.repository.TipoEquipoRepository;
import com.puce.resourceloop.shared.error.ConflictException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Casos de uso de tipos de equipo. */
@Service
@Transactional
@PreAuthorize("hasRole('ADMIN_ORG')")
public class TipoEquipoService {

    private final TipoEquipoRepository repository;

    public TipoEquipoService(TipoEquipoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<TipoEquipoResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(TipoEquipoResponse::desde);
    }

    public TipoEquipoResponse crear(TipoEquipoRequest request) {
        if (repository.existsByNombre(request.nombre())) {
            throw new ConflictException("Ya existe un tipo de equipo llamado " + request.nombre());
        }
        TipoEquipo tipo = new TipoEquipo();
        tipo.setNombre(request.nombre());
        return TipoEquipoResponse.desde(repository.save(tipo));
    }
}
