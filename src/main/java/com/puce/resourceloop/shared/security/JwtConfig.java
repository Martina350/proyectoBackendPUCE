package com.puce.resourceloop.shared.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.puce.resourceloop.usuarios.model.Rol;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.core.Authentication;

/** Configura la firma HS256 del JWT y la conversión del token a UsuarioAutenticado. */
@Configuration
@EnableConfigurationProperties(JwtConfig.JwtProperties.class)
public class JwtConfig {

    /** Propiedades app.jwt: secreto (mínimo 32 caracteres) y duración del token. */
    @Validated
    @ConfigurationProperties("app.jwt")
    public record JwtProperties(@NotNull @Size(min = 32) String secret, @NotNull Duration expiracion) {
    }

    @Bean
    JwtEncoder jwtEncoder(JwtProperties props) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(clave(props)));
    }

    @Bean
    JwtDecoder jwtDecoder(JwtProperties props) {
        return NimbusJwtDecoder.withSecretKey(clave(props)).macAlgorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    Converter<Jwt, UsernamePasswordAuthenticationToken> usuarioAutenticadoConverter() {
        return jwt -> {
            try {
                String org = jwt.getClaimAsString("org");
                Rol rol = Rol.valueOf(jwt.getClaimAsString("rol"));
                var usuario = new UsuarioAutenticado(
                        UUID.fromString(jwt.getSubject()), org == null ? null : UUID.fromString(org), rol);
                return new UsernamePasswordAuthenticationToken(
                        usuario, jwt.getTokenValue(), List.of(new SimpleGrantedAuthority("ROLE_" + rol.name())));
            } catch (IllegalArgumentException | NullPointerException e) {
                throw new org.springframework.security.authentication.BadCredentialsException("Token con claims inválidas", e);
            }
        };
    }

    private static SecretKey clave(JwtProperties props) {
        return new SecretKeySpec(props.secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }
}
