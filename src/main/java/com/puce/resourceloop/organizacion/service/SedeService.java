package com.puce.resourceloop.organizacion.service;

import com.puce.resourceloop.organizacion.dto.SedeRequest;
import com.puce.resourceloop.organizacion.dto.SedeResponse;
import com.puce.resourceloop.organizacion.model.Sede;
import com.puce.resourceloop.organizacion.repository.SedeRepository;
import com.puce.resourceloop.shared.error.ConflictException;
import com.puce.resourceloop.shared.error.NotFoundException;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Casos de uso de sedes de la organización del usuario autenticado. */
@Service
@Transactional
@PreAuthorize("hasRole('ADMIN_ORG')")
public class SedeService {

    private final SedeRepository repository;

    public SedeService(SedeRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<SedeResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(SedeResponse::desde);
    }

    @Transactional(readOnly = true)
    public SedeResponse obtener(UUID id) {
        return repository.findById(id).map(SedeResponse::desde)
                .orElseThrow(() -> new NotFoundException("Sede no encontrada"));
    }

    public SedeResponse crear(SedeRequest request) {
        if (repository.existsByNombre(request.nombre())) {
            throw new ConflictException("Ya existe una sede llamada " + request.nombre());
        }
        Sede sede = new Sede();
        sede.setNombre(request.nombre());
        return SedeResponse.desde(repository.save(sede));
    }
}
