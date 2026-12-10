package com.puce.resourceloop.organizacion.service;

import com.puce.resourceloop.organizacion.api.OrganizacionApi;
import com.puce.resourceloop.organizacion.dto.OrganizacionRequest;
import com.puce.resourceloop.organizacion.dto.OrganizacionResponse;
import com.puce.resourceloop.organizacion.model.Organizacion;
import com.puce.resourceloop.organizacion.repository.OrganizacionRepository;
import com.puce.resourceloop.organizacion.repository.SedeRepository;
import com.puce.resourceloop.shared.error.ConflictException;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Casos de uso de organizaciones. */
@Service
@Transactional
public class OrganizacionService implements OrganizacionApi {

    private final OrganizacionRepository repository;
    private final SedeRepository sedes;

    public OrganizacionService(OrganizacionRepository repository, SedeRepository sedes) {
        this.repository = repository;
        this.sedes = sedes;
    }

    @PreAuthorize("hasRole('SUPERADMIN')")
    public OrganizacionResponse crear(OrganizacionRequest request) {
        if (repository.existsByCodigo(request.codigo())) {
            throw new ConflictException("Ya existe una organización con el código " + request.codigo());
        }
        Organizacion org = new Organizacion();
        org.setCodigo(request.codigo());
        org.setNombre(request.nombre());
        return OrganizacionResponse.desde(repository.save(org));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existe(UUID id) {
        return repository.existsById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeSede(UUID sedeId) {
        return sedes.existsById(sedeId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UUID> buscarIdPorCodigo(String codigo) {
        return repository.findByCodigo(codigo).map(Organizacion::getId);
    }
}
