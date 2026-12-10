package com.puce.resourceloop.usuarios.service;

import com.puce.resourceloop.organizacion.api.OrganizacionApi;
import com.puce.resourceloop.shared.security.JwtTokenService;
import com.puce.resourceloop.usuarios.dto.LoginRequest;
import com.puce.resourceloop.usuarios.dto.LoginResponse;
import com.puce.resourceloop.usuarios.model.Usuario;
import com.puce.resourceloop.usuarios.repository.UsuarioRepository;
import java.util.Optional;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Inicio de sesión: verifica la contraseña con BCrypt y emite el JWT. */
@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UsuarioRepository usuarios;
    private final OrganizacionApi organizaciones;
    private final PasswordEncoder encoder;
    private final JwtTokenService tokens;

    public AuthService(UsuarioRepository usuarios, OrganizacionApi organizaciones,
                       PasswordEncoder encoder, JwtTokenService tokens) {
        this.usuarios = usuarios;
        this.organizaciones = organizaciones;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        String codigo = request.codigoOrganizacion();
        Optional<Usuario> candidato = (codigo == null || codigo.isBlank())
                ? usuarios.findByOrganizacionIdIsNullAndEmail(email)
                : organizaciones.buscarIdPorCodigo(codigo.trim().toLowerCase())
                        .flatMap(orgId -> usuarios.findByOrganizacionIdAndEmail(orgId, email));
        Usuario usuario = candidato
                .filter(u -> encoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));
        var token = tokens.emitir(usuario.getId(), usuario.getOrganizacionId(), usuario.getRol());
        return new LoginResponse(token.token(), token.expiraEn());
    }
}
