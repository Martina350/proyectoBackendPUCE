package com.puce.resourceloop.shared.config;

import com.puce.resourceloop.usuarios.api.UsuariosApi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Crea el SUPERADMIN de desarrollo con la contraseña de SUPERADMIN_PASSWORD. */
@Component
@Profile("dev")
public class DevDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);

    private final UsuariosApi usuariosApi;
    private final String email;
    private final String password;

    public DevDataSeeder(UsuariosApi usuariosApi,
                         @Value("${app.dev.superadmin.email}") String email,
                         @Value("${app.dev.superadmin.password:}") String password) {
        this.usuariosApi = usuariosApi;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (password.isBlank()) {
            log.warn("SUPERADMIN_PASSWORD no está definida: no se crea el SUPERADMIN de desarrollo");
            return;
        }
        usuariosApi.asegurarSuperAdmin(email, password);
        log.info("SUPERADMIN de desarrollo disponible: {}", email);
    }
}
