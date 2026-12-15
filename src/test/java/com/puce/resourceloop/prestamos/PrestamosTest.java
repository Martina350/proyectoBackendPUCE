package com.puce.resourceloop.prestamos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.puce.resourceloop.ApiHelper;
import com.puce.resourceloop.ApiHelper.Entorno;
import com.puce.resourceloop.IntegracionBaseTest;
import com.puce.resourceloop.prestamos.api.DevolucionRegistrada;
import com.puce.resourceloop.prestamos.api.EntregaRegistrada;
import com.puce.resourceloop.usuarios.api.UsuariosApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Criterios de aceptación de la fase 4: entrega, devoluciones parciales y doble devolución. */
@RecordApplicationEvents
class PrestamosTest extends IntegracionBaseTest {

    private static final String T10 = "2030-01-01T10:00:00Z";
    private static final String T12 = "2030-01-01T12:00:00Z";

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
    void laEntregaDejaLaReservaEnEntregadaYSoloSePuedeEntregarUnaVez() throws Exception {
        Entorno a = api.crearEntorno("pre");
        String reservaId = reservarUnidades(a, api.crearUnidad(a, "E-1"));

        entregar(a.encargado(), reservaId).andExpect(status().isCreated())
                .andExpect(jsonPath("$.reservaId").value(reservaId));
        estadoReserva(a, reservaId).andExpect(jsonPath("$.estado").value("ENTREGADA"));
        assertThat(eventos.stream(EntregaRegistrada.class).filter(e -> e.reservaId().toString().equals(reservaId)))
                .hasSize(1);

        entregar(a.encargado(), reservaId).andExpect(status().isUnprocessableContent());
    }

    @Test
    void soloElEncargadoEntrega() throws Exception {
        Entorno a = api.crearEntorno("prr");
        String reservaId = reservarUnidades(a, api.crearUnidad(a, "R-1"));
        entregar(a.solicitante(), reservaId).andExpect(status().isForbidden());
        entregar(a.admin(), reservaId).andExpect(status().isForbidden());
        entregar(a.encargado(), "00000000-0000-0000-0000-000000000000").andExpect(status().isNotFound());
    }

    @Test
    void unaReservaCanceladaNoSeEntrega() throws Exception {
        Entorno a = api.crearEntorno("prc");
        String reservaId = reservarUnidades(a, api.crearUnidad(a, "C-1"));
        mvc.perform(post("/api/v1/reservas/" + reservaId + "/cancelacion").header("Authorization", "Bearer " + a.solicitante()))
                .andExpect(status().isOk());
        entregar(a.encargado(), reservaId).andExpect(status().isUnprocessableContent());
    }

    @Test
    void unaDevolucionParcialMantieneEntregadaYLaSegundaCierra() throws Exception {
        Entorno a = api.crearEntorno("prp");
        String u1 = api.crearUnidad(a, "P-1");
        String u2 = api.crearUnidad(a, "P-2");
        String reservaId = reservarUnidades(a, u1, u2);
        String prestamoId = JsonPath.read(entregar(a.encargado(), reservaId).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");

        devolver(a.encargado(), prestamoId, item(u1, "OK")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.estadoReserva").value("ENTREGADA"));
        estadoReserva(a, reservaId).andExpect(jsonPath("$.estado").value("ENTREGADA"));

        devolver(a.encargado(), prestamoId, item(u2, "DANADO")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.estadoReserva").value("CERRADA"))
                .andExpect(jsonPath("$.items[0].condicion").value("DANADO"));
        estadoReserva(a, reservaId).andExpect(jsonPath("$.estado").value("CERRADA"))
                .andExpect(jsonPath("$.items[0].activo").value(false))
                .andExpect(jsonPath("$.items[1].activo").value(false));
        // Al cerrarse, el rango queda libre para otra reserva.
        reservarUnidades(a, u1, u2);

        assertThat(eventos.stream(DevolucionRegistrada.class).filter(e -> e.prestamoId().toString().equals(prestamoId)))
                .extracting(DevolucionRegistrada::completa).containsExactly(false, true);
    }

    @Test
    void devolverUnItemYaDevueltoDa422() throws Exception {
        Entorno a = api.crearEntorno("prd");
        String u1 = api.crearUnidad(a, "D-1");
        String u2 = api.crearUnidad(a, "D-2");
        String prestamoId = JsonPath.read(entregar(a.encargado(), reservarUnidades(a, u1, u2))
                .andReturn().getResponse().getContentAsString(), "$.id");

        devolver(a.encargado(), prestamoId, item(u1, "OK")).andExpect(status().isCreated());
        devolver(a.encargado(), prestamoId, item(u1, "OK")).andExpect(status().isUnprocessableContent());
        // Un mismo item repetido dentro de una petición también es 422 y no deja nada a medias.
        devolver(a.encargado(), prestamoId, item(u2, "OK"), item(u2, "FALTANTE")).andExpect(status().isUnprocessableContent());
        devolver(a.encargado(), prestamoId, item(u2, "FALTANTE")).andExpect(status().isCreated());
        // Con todo devuelto, devolver otra vez sigue dando 422.
        devolver(a.encargado(), prestamoId, item(u2, "OK")).andExpect(status().isUnprocessableContent());
    }

    @Test
    void unaUnidadAjenaAlPrestamoDa422YUnPrestamoDeOtraOrganizacionDa404() throws Exception {
        Entorno a = api.crearEntorno("pra");
        Entorno b = api.crearEntorno("prb");
        String u1 = api.crearUnidad(a, "A-1");
        String ajena = api.crearUnidad(a, "A-2");
        String prestamoId = JsonPath.read(entregar(a.encargado(), reservarUnidades(a, u1))
                .andReturn().getResponse().getContentAsString(), "$.id");

        devolver(a.encargado(), prestamoId, item(ajena, "OK")).andExpect(status().isUnprocessableContent());
        devolver(b.encargado(), prestamoId, item(u1, "OK")).andExpect(status().isNotFound());
        devolver(a.encargado(), prestamoId).andExpect(status().isBadRequest());
    }

    // ---- ayudas ----

    private String reservarUnidades(Entorno a, String... unidades) throws Exception {
        String ids = "\"" + String.join("\",\"", unidades) + "\"";
        String body = mvc.perform(post("/api/v1/reservas").header("Authorization", "Bearer " + a.solicitante())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"unidadIds\":[" + ids + "],\"inicio\":\"" + T10 + "\",\"fin\":\"" + T12 + "\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions entregar(String token, String reservaId) throws Exception {
        return mvc.perform(post("/api/v1/reservas/" + reservaId + "/entrega").header("Authorization", "Bearer " + token));
    }

    private ResultActions devolver(String token, String prestamoId, String... items) throws Exception {
        return mvc.perform(post("/api/v1/prestamos/" + prestamoId + "/devoluciones")
                .header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON)
                .content("{\"items\":[" + String.join(",", items) + "]}"));
    }

    private static String item(String unidadId, String condicion) {
        return "{\"unidadId\":\"" + unidadId + "\",\"condicion\":\"" + condicion + "\"}";
    }

    private ResultActions estadoReserva(Entorno a, String reservaId) throws Exception {
        return mvc.perform(get("/api/v1/reservas/" + reservaId).header("Authorization", "Bearer " + a.encargado()))
                .andExpect(status().isOk());
    }
}
