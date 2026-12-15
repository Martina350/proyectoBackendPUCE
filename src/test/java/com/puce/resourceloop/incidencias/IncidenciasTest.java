package com.puce.resourceloop.incidencias;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.puce.resourceloop.ApiHelper;
import com.puce.resourceloop.ApiHelper.Entorno;
import com.puce.resourceloop.IntegracionBaseTest;
import com.puce.resourceloop.incidencias.api.IncidenciaRegistrada;
import com.puce.resourceloop.usuarios.api.UsuariosApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Criterio de aceptación de la fase 4: una incidencia saca la unidad a MANTENIMIENTO y marca reservas futuras. */
@RecordApplicationEvents
class IncidenciasTest extends IntegracionBaseTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    UsuariosApi usuariosApi;
    @Autowired
    ApplicationEvents eventos;

    ApiHelper api;

    @BeforeEach
    void preparar() {
        usuariosApi.asegurarSuperAdmin(ApiHelper.SA_EMAIL, ApiHelper.SA_PASSWORD);
        api = new ApiHelper(mvc);
    }

    @Test
    void laIncidenciaPasaLaUnidadAMantenimientoYMarcaLasReservasFuturas() throws Exception {
        Entorno a = api.crearEntorno("inc");
        String unidad = api.crearUnidad(a, "I-1");
        String otra = api.crearUnidad(a, "I-2");
        String futura = reservar(a, unidad);
        String deOtraUnidad = reservar(a, otra);

        String body = incidencia(a.encargado(), unidad, "Lente rota").andExpect(status().isCreated())
                .andExpect(jsonPath("$.unidadId").value(unidad)).andReturn().getResponse().getContentAsString();

        mvc.perform(get("/api/v1/unidades").header("Authorization", "Bearer " + a.encargado()))
                .andExpect(jsonPath("$.content[?(@.id=='" + unidad + "')].estado").value("MANTENIMIENTO"))
                .andExpect(jsonPath("$.content[?(@.id=='" + otra + "')].estado").value("OPERATIVA"));
        reserva(a, futura).andExpect(jsonPath("$.items[0].requiereRevision").value(true));
        reserva(a, deOtraUnidad).andExpect(jsonPath("$.items[0].requiereRevision").value(false));
        String incidenciaId = JsonPath.read(body, "$.id");
        assertThat(eventos.stream(IncidenciaRegistrada.class).filter(e -> e.incidenciaId().toString().equals(incidenciaId)))
                .hasSize(1);
    }

    @Test
    void validacionesYPermisos() throws Exception {
        Entorno a = api.crearEntorno("ind");
        String unidad = api.crearUnidad(a, "V-1");
        incidencia(a.solicitante(), unidad, "x").andExpect(status().isForbidden());
        incidencia(a.admin(), unidad, "x").andExpect(status().isForbidden());
        incidencia(a.encargado(), unidad, "").andExpect(status().isBadRequest());
        incidencia(a.encargado(), "00000000-0000-0000-0000-000000000000", "x").andExpect(status().isNotFound());
    }

    // ---- ayudas ----

    private ResultActions incidencia(String token, String unidadId, String descripcion) throws Exception {
        return mvc.perform(post("/api/v1/incidencias").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"unidadId\":\"" + unidadId + "\",\"descripcion\":\"" + descripcion + "\"}"));
    }

    private String reservar(Entorno a, String unidad) throws Exception {
        String body = mvc.perform(post("/api/v1/reservas").header("Authorization", "Bearer " + a.solicitante())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"unidadIds\":[\"" + unidad + "\"],\"inicio\":\"2030-02-01T10:00:00Z\",\"fin\":\"2030-02-01T12:00:00Z\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions reserva(Entorno a, String reservaId) throws Exception {
        return mvc.perform(get("/api/v1/reservas/" + reservaId).header("Authorization", "Bearer " + a.encargado()))
                .andExpect(status().isOk());
    }
}
