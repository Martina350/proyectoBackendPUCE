package com.puce.resourceloop.usuarios.service;

import com.puce.resourceloop.organizacion.api.OrganizacionApi;
import com.puce.resourceloop.shared.error.BusinessRuleException;
import com.puce.resourceloop.shared.error.ConflictException;
import com.puce.resourceloop.shared.error.NotFoundException;
import com.puce.resourceloop.shared.security.UsuarioAutenticado;
import com.puce.resourceloop.usuarios.api.UsuariosApi;
import com.puce.resourceloop.usuarios.dto.UsuarioRequest;
import com.puce.resourceloop.usuarios.dto.UsuarioResponse;
import com.puce.resourceloop.usuarios.dto.UsuarioUpdateRequest;
import com.puce.resourceloop.usuarios.model.Rol;
import com.puce.resourceloop.usuarios.model.Usuario;
import com.puce.resourceloop.usuarios.repository.UsuarioRepository;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Casos de uso de usuarios. */
@Service
@Transactional
public class UsuarioService implements UsuariosApi {

    private final UsuarioRepository repository;
    private final OrganizacionApi organizaciones;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repository, OrganizacionApi organizaciones, PasswordEncoder encoder) {
        this.repository = repository;
        this.organizaciones = organizaciones;
        this.encoder = encoder;
    }

    @PreAuthorize("hasAnyRole('ADMIN_ORG', 'SUPERADMIN')")
    public UsuarioResponse crear(UsuarioRequest request) {
        UsuarioAutenticado actor = UsuarioAutenticado.actual();
        if (request.rol() == Rol.SUPERADMIN) {
            throw new BusinessRuleException("No se puede crear un SUPERADMIN por la API");
        }
        UUID orgId = actor.rol() == Rol.SUPERADMIN ? request.organizacionId() : actor.tenantId();
        if (orgId == null) {
            throw new BusinessRuleException("organizacionId es obligatorio para un SUPERADMIN");
        }
        if (!organizaciones.existe(orgId)) {
            throw new NotFoundException("Organización no encontrada");
        }
        String email = normalizar(request.email());
        if (repository.existsByOrganizacionIdAndEmail(orgId, email)) {
            throw new ConflictException("Ya existe un usuario con el email " + email + " en la organización");
        }
        Usuario u = new Usuario();
        u.setOrganizacionId(orgId);
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(request.password()));
        u.setRol(request.rol());
        return UsuarioResponse.desde(repository.save(u));
    }

    @PreAuthorize("hasRole('ADMIN_ORG')")
    @Transactional(readOnly = true)
    public Page<UsuarioResponse> listar(Pageable pageable) {
        return repository.findByOrganizacionId(UsuarioAutenticado.actual().tenantId(), pageable)
                .map(UsuarioResponse::desde);
    }

    @PreAuthorize("hasRole('ADMIN_ORG')")
    public UsuarioResponse actualizar(UUID id, UsuarioUpdateRequest request) {
        UUID tenant = UsuarioAutenticado.actual().tenantId();
        Usuario u = repository.findById(id)
                .filter(x -> tenant.equals(x.getOrganizacionId()))
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        if (request.rol() != null) {
            if (request.rol() == Rol.SUPERADMIN) {
                throw new BusinessRuleException("No se puede asignar el rol SUPERADMIN");
            }
            u.setRol(request.rol());
        }
        if (request.password() != null) {
            u.setPasswordHash(encoder.encode(request.password()));
        }
        return UsuarioResponse.desde(u);
    }

    @Override
    public void asegurarSuperAdmin(String email, String password) {
        String normalizado = normalizar(email);
        if (repository.existsByOrganizacionIdIsNullAndEmail(normalizado)) {
            return;
        }
        Usuario u = new Usuario();
        u.setEmail(normalizado);
        u.setPasswordHash(encoder.encode(password));
        u.setRol(Rol.SUPERADMIN);
        repository.save(u);
    }

    private static String normalizar(String email) {
        return email.trim().toLowerCase();
    }
}
