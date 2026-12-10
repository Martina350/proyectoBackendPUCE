package com.puce.resourceloop.shared.security;

import com.puce.resourceloop.usuarios.model.Rol;
import java.time.Instant;
import java.util.UUID;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Emite el JWT con las claims sub (usuario), org (tenant) y rol. */
@Service
public class JwtTokenService {

    /** Token firmado y su instante de expiración. */
    public record TokenEmitido(String token, Instant expiraEn) {
    }

    private final JwtEncoder encoder;
    private final JwtConfig.JwtProperties props;

    public JwtTokenService(JwtEncoder encoder, JwtConfig.JwtProperties props) {
        this.encoder = encoder;
        this.props = props;
    }

    public TokenEmitido emitir(UUID usuarioId, UUID tenantId, Rol rol) {
        Instant ahora = Instant.now();
        Instant expira = ahora.plus(props.expiracion());
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .subject(usuarioId.toString())
                .claim("rol", rol.name())
                .issuedAt(ahora)
                .expiresAt(expira);
        if (tenantId != null) {
            claims.claim("org", tenantId.toString());
        }
        String token = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims.build())).getTokenValue();
        return new TokenEmitido(token, expira);
    }
}
