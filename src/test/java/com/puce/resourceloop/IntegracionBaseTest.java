package com.puce.resourceloop;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Base de las pruebas de integración.
 * Si existe TEST_DB_URL se usa ese PostgreSQL local (TEST_DB_USER y TEST_DB_PASSWORD);
 * si no, se levanta un contenedor con Testcontainers, que requiere Docker.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class IntegracionBaseTest {

    private static final PostgreSQLContainer POSTGRES = usaBaseLocal() ? null : arrancarContenedor();

    private static boolean usaBaseLocal() {
        String url = System.getenv("TEST_DB_URL");
        return url != null && !url.isBlank();
    }

    private static PostgreSQLContainer arrancarContenedor() {
        PostgreSQLContainer contenedor = new PostgreSQLContainer("postgres:16");
        contenedor.start();
        return contenedor;
    }

    @DynamicPropertySource
    static void propiedades(DynamicPropertyRegistry r) {
        if (usaBaseLocal()) {
            r.add("spring.datasource.url", () -> System.getenv("TEST_DB_URL"));
            r.add("spring.datasource.username", () -> envONull("TEST_DB_USER", "resourceloop"));
            r.add("spring.datasource.password", () -> envONull("TEST_DB_PASSWORD", "resourceloop"));
        } else {
            r.add("spring.datasource.url", POSTGRES::getJdbcUrl);
            r.add("spring.datasource.username", POSTGRES::getUsername);
            r.add("spring.datasource.password", POSTGRES::getPassword);
        }
        r.add("app.jwt.secret", () -> "secreto-de-pruebas-con-mas-de-32-caracteres");
    }

    private static String envONull(String nombre, String porDefecto) {
        String valor = System.getenv(nombre);
        return valor == null || valor.isBlank() ? porDefecto : valor;
    }
}
