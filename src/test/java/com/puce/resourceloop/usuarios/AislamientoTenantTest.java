package com.puce.resourceloop.usuarios;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.puce.resourceloop.IntegracionBaseTest;
import com.puce.resourceloop.usuarios.api.UsuariosApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Criterios de aceptación de la fase 1: login, aislamiento por organización y códigos 401/403/404. */
class AislamientoTenantTest extends IntegracionBaseTest {

    private static final String SA_EMAIL = "superadmin@test.local";
    private static final String SA_PASSWORD = "superadmin-pass-1";
    private static final String PASSWORD = "clave-segura-1";

    @Autowired
    MockMvc mvc;
    @Autowired
    UsuariosApi usuariosApi;

    @BeforeEach
    void sembrarSuperAdmin() {
        usuariosApi.asegurarSuperAdmin(SA_EMAIL, SA_PASSWORD);
    }

    @Test
    void aislamientoEntreOrganizaciones() throws Exception {
        String sa = login(null, SA_EMAIL, SA_PASSWORD);
        Org a = crearOrganizacion(sa, "a");
        Org b = crearOrganizacion(sa, "b");
        String adminA = login(a.codigo, "admin@a.test", PASSWORD);
        String adminB = login(b.codigo, "admin@b.test", PASSWORD);

        crearSede(adminA, "Matriz A");
        String sedeB = crearSede(adminB, "Matriz B");

        // El admin de A solo ve sus sedes.
        mvc.perform(get("/api/v1/sedes").header("Authorization", "Bearer " + adminA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].nombre").value("Matriz A"));

        // Crea un usuario en su organización y solo ve los de A.
        mvc.perform(post("/api/v1/usuarios").header("Authorization", "Bearer " + adminA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"solicitante@a.test\",\"password\":\"" + PASSWORD + "\",\"rol\":\"SOLICITANTE\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.organizacionId").value(a.id));
        mvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer " + adminA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2));

        // Pedir una sede de B siendo de A responde 404.
        mvc.perform(get("/api/v1/sedes/" + sedeB).header("Authorization", "Bearer " + adminA))
                .andExpect(status().isNotFound());
    }

    @Test
    void sinTokenResponde401() throws Exception {
        mvc.perform(get("/api/v1/sedes")).andExpect(status().isUnauthorized());
    }

    @Test
    void rolInsuficienteResponde403() throws Exception {
        String sa = login(null, SA_EMAIL, SA_PASSWORD);
        Org org = crearOrganizacion(sa, "rol");
        String admin = login(org.codigo, "admin@rol.test", PASSWORD);
        mvc.perform(post("/api/v1/organizaciones").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"x-" + System.nanoTime() + "\",\"nombre\":\"X\"}"))
                .andExpect(status().isForbidden());
        // El SUPERADMIN tampoco puede usar los endpoints de sedes.
        mvc.perform(get("/api/v1/sedes").header("Authorization", "Bearer " + sa)).andExpect(status().isForbidden());
    }

    @Test
    void credencialesInvalidasResponden401() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + SA_EMAIL + "\",\"password\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized());
    }

    // ---- ayudas ----

    private record Org(String id, String codigo) {
    }

    /** Crea una organización con su ADMIN_ORG (admin@{prefijo}.test) y devuelve sus datos. */
    private Org crearOrganizacion(String saToken, String prefijo) throws Exception {
        String codigo = prefijo + Long.toString(System.nanoTime(), 36);
        String body = mvc.perform(post("/api/v1/organizaciones").header("Authorization", "Bearer " + saToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"" + codigo + "\",\"nombre\":\"Org " + codigo + "\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.id");
        mvc.perform(post("/api/v1/usuarios").header("Authorization", "Bearer " + saToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@" + prefijo + ".test\",\"password\":\"" + PASSWORD
                                + "\",\"rol\":\"ADMIN_ORG\",\"organizacionId\":\"" + id + "\"}"))
                .andExpect(status().isCreated());
        return new Org(id, codigo);
    }

    private String crearSede(String token, String nombre) throws Exception {
        String body = mvc.perform(post("/api/v1/sedes").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"" + nombre + "\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private String login(String codigo, String email, String password) throws Exception {
        String org = codigo == null ? "" : "\"codigoOrganizacion\":\"" + codigo + "\",";
        String body = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{" + org + "\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }
}
