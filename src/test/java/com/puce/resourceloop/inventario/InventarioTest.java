package com.puce.resourceloop.inventario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.puce.resourceloop.IntegracionBaseTest;
import com.puce.resourceloop.inventario.api.EstadoUnidad;
import com.puce.resourceloop.inventario.api.EstadoUnidadCambiado;
import com.puce.resourceloop.usuarios.api.UsuariosApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;

/** Criterios de aceptación de la fase 2: código único por organización, estados y eventos. */
@RecordApplicationEvents
class InventarioTest extends IntegracionBaseTest {

    private static final String SA_EMAIL = "superadmin@test.local";
    private static final String SA_PASSWORD = "superadmin-pass-1";
    private static final String PASSWORD = "clave-segura-1";
    private static final String DESDE = "2030-01-01T10:00:00Z";
    private static final String HASTA = "2030-01-01T12:00:00Z";

    @Autowired
    MockMvc mvc;
    @Autowired
    UsuariosApi usuariosApi;
    @Autowired
    ApplicationEvents eventos;

    /** Organización con admin, encargado, solicitante, una sede y un tipo de equipo. */
    private record Entorno(String admin, String encargado, String solicitante, String sedeId, String tipoId) {
    }

    @BeforeEach
    void sembrarSuperAdmin() {
        usuariosApi.asegurarSuperAdmin(SA_EMAIL, SA_PASSWORD);
    }

    @Test
    void codigoRepetidoEnLaMismaOrganizacionDa409YEnOtraSeAcepta() throws Exception {
        Entorno a = crearEntorno("inva");
        Entorno b = crearEntorno("invb");

        crearUnidad(a, "CAM-001");
        mvc.perform(post("/api/v1/unidades").header("Authorization", "Bearer " + a.encargado)
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpoUnidad(a, "CAM-001")))
                .andExpect(status().isConflict());
        crearUnidad(b, "CAM-001");
    }

    @Test
    void unaUnidadRetiradaNoVuelveAOtroEstadoYCadaCambioPublicaUnEvento() throws Exception {
        Entorno a = crearEntorno("invr");
        String id = crearUnidad(a, "OSC-001");

        cambiarEstado(a, id, "MANTENIMIENTO").andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("MANTENIMIENTO"));
        cambiarEstado(a, id, "OPERATIVA").andExpect(status().isOk());
        cambiarEstado(a, id, "RETIRADA").andExpect(status().isOk());
        cambiarEstado(a, id, "OPERATIVA").andExpect(status().isUnprocessableContent());
        cambiarEstado(a, id, "MANTENIMIENTO").andExpect(status().isUnprocessableContent());

        var cambios = eventos.stream(EstadoUnidadCambiado.class).filter(e -> e.unidadId().toString().equals(id)).toList();
        assertThat(cambios).hasSize(3);
        assertThat(cambios.get(2).anterior()).isEqualTo(EstadoUnidad.OPERATIVA);
        assertThat(cambios.get(2).nuevo()).isEqualTo(EstadoUnidad.RETIRADA);
    }

    @Test
    void disponiblesSoloDevuelveOperativasDeLaPropiaOrganizacion() throws Exception {
        Entorno a = crearEntorno("invd");
        Entorno b = crearEntorno("inve");
        String operativa = crearUnidad(a, "LAP-001");
        String enMantenimiento = crearUnidad(a, "LAP-002");
        crearUnidad(b, "LAP-003");
        cambiarEstado(a, enMantenimiento, "MANTENIMIENTO").andExpect(status().isOk());

        mvc.perform(get("/api/v1/unidades/disponibles").header("Authorization", "Bearer " + a.solicitante)
                        .param("desde", DESDE).param("hasta", HASTA).param("sedeId", a.sedeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(operativa));

        mvc.perform(get("/api/v1/unidades/disponibles").header("Authorization", "Bearer " + a.solicitante)
                        .param("desde", HASTA).param("hasta", DESDE))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void rolesYAislamiento() throws Exception {
        Entorno a = crearEntorno("invf");
        Entorno b = crearEntorno("invg");

        mvc.perform(post("/api/v1/unidades").header("Authorization", "Bearer " + a.solicitante)
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpoUnidad(a, "X-1")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/tipos-equipo").header("Authorization", "Bearer " + a.encargado)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Otro\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/tipos-equipo").header("Authorization", "Bearer " + a.admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1));

        // Una unidad de A no puede apuntar a la sede ni al tipo de B.
        mvc.perform(post("/api/v1/unidades").header("Authorization", "Bearer " + a.encargado)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"Y-1\",\"tipoEquipoId\":\"" + a.tipoId + "\",\"sedeId\":\"" + b.sedeId + "\"}"))
                .andExpect(status().isNotFound());
        // Ni cambiar el estado de una unidad de B.
        String unidadB = crearUnidad(b, "B-1");
        cambiarEstado(a, unidadB, "MANTENIMIENTO").andExpect(status().isNotFound());
    }

    // ---- ayudas ----

    private Entorno crearEntorno(String prefijo) throws Exception {
        String sa = login(null, SA_EMAIL, SA_PASSWORD);
        String codigo = prefijo + Long.toString(System.nanoTime(), 36);
        String orgBody = json(post("/api/v1/organizaciones"), sa, "{\"codigo\":\"" + codigo + "\",\"nombre\":\"Org " + codigo + "\"}");
        String orgId = JsonPath.read(orgBody, "$.id");
        json(post("/api/v1/usuarios"), sa, usuario("admin@" + prefijo + ".test", "ADMIN_ORG", orgId));
        String admin = login(codigo, "admin@" + prefijo + ".test", PASSWORD);
        json(post("/api/v1/usuarios"), admin, usuario("encargado@" + prefijo + ".test", "ENCARGADO", null));
        json(post("/api/v1/usuarios"), admin, usuario("solicitante@" + prefijo + ".test", "SOLICITANTE", null));
        String sedeId = JsonPath.read(json(post("/api/v1/sedes"), admin, "{\"nombre\":\"Matriz\"}"), "$.id");
        String tipoId = JsonPath.read(json(post("/api/v1/tipos-equipo"), admin, "{\"nombre\":\"Equipo\"}"), "$.id");
        return new Entorno(admin, login(codigo, "encargado@" + prefijo + ".test", PASSWORD),
                login(codigo, "solicitante@" + prefijo + ".test", PASSWORD), sedeId, tipoId);
    }

    private static String usuario(String email, String rol, String orgId) {
        String org = orgId == null ? "" : ",\"organizacionId\":\"" + orgId + "\"";
        return "{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\",\"rol\":\"" + rol + "\"" + org + "}";
    }

    private static String cuerpoUnidad(Entorno e, String codigo) {
        return "{\"codigo\":\"" + codigo + "\",\"tipoEquipoId\":\"" + e.tipoId + "\",\"sedeId\":\"" + e.sedeId + "\"}";
    }

    private String crearUnidad(Entorno e, String codigo) throws Exception {
        return JsonPath.read(json(post("/api/v1/unidades"), e.encargado, cuerpoUnidad(e, codigo)), "$.id");
    }

    private org.springframework.test.web.servlet.ResultActions cambiarEstado(Entorno e, String id, String estado) throws Exception {
        return mvc.perform(patch("/api/v1/unidades/" + id + "/estado").header("Authorization", "Bearer " + e.encargado)
                .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"" + estado + "\"}"));
    }

    /** Ejecuta una petición POST autenticada que debe responder 201 y devuelve el cuerpo. */
    private String json(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder req, String token, String body) throws Exception {
        return mvc.perform(req.header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
    }

    private String login(String codigo, String email, String password) throws Exception {
        String org = codigo == null ? "" : "\"codigoOrganizacion\":\"" + codigo + "\",";
        String body = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{" + org + "\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }
}
