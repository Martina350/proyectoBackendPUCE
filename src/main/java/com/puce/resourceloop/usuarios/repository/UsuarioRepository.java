package com.puce.resourceloop.usuarios.repository;

import com.puce.resourceloop.usuarios.model.Rol;
import com.puce.resourceloop.usuarios.model.Usuario;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de usuarios. */
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    Optional<Usuario> findByOrganizacionIdAndEmail(UUID organizacionId, String email);

    Optional<Usuario> findByOrganizacionIdIsNullAndEmail(String email);

    boolean existsByOrganizacionIdAndEmail(UUID organizacionId, String email);

    boolean existsByOrganizacionIdIsNullAndEmail(String email);

    Page<Usuario> findByOrganizacionId(UUID organizacionId, Pageable pageable);
}
