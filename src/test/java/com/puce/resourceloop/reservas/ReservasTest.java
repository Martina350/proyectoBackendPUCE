package com.puce.resourceloop.reservas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.puce.resourceloop.ApiHelper;
import com.puce.resourceloop.ApiHelper.Entorno;
import com.puce.resourceloop.IntegracionBaseTest;
import com.puce.resourceloop.reservas.api.ReservaCancelada;
import com.puce.resourceloop.reservas.api.ReservaCreada;
import com.puce.resourceloop.usuarios.api.UsuariosApi;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Criterios de aceptación de la fase 3: sin superposición, todo o nada y rango liberado al cancelar. */
@RecordApplicationEvents
class ReservasTest extends IntegracionBaseTest {

    private static final String T10 = "2030-01-01T10:00:00Z";
    private static final String T12 = "2030-01-01T12:00:00Z";
    private static final String T14 = "2030-01-01T14:00:00Z";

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
    void dosHilosQueReservanLoMismoObtienenUn201YUn409() throws Exception {
        Entorno a = api.crearEntorno("rsh");
        String unidad = api.crearUnidad(a, "CAM-001");
        CountDownLatch salida = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<Future<Integer>> intentos = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                intentos.add(pool.submit(() -> {
                    salida.await();
                    return reservar(a.solicitante(), T10, T12, unidad).andReturn().getResponse().getStatus();
                }));
            }
            salida.countDown();
            List<Integer> codigos = new ArrayList<>();
            for (Future<Integer> f : intentos) {
                codigos.add(f.get());
            }
            Collections.sort(codigos);
            assertThat(codigos).containsExactly(201, 409);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void reservaDeTresEquiposConUnConflictoDa409NombraElEquipoYNoDejaFilas() throws Exception {
        Entorno a = api.crearEntorno("rst");
        String u1 = api.crearUnidad(a, "UNI-1");
        String u2 = api.crearUnidad(a, "UNI-2");
        String u3 = api.crearUnidad(a, "UNI-3");
        reservar(a.solicitante(), T10, T12, u3).andExpect(status().isCreated());

        // La tercera unidad choca: u1 y u2 ya se habían insertado y deben revertirse.
        reservar(a.solicitante(), T10, T12, u1, u2, u3)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("UNI-3")));

        mvc.perform(get("/api/v1/reservas").header("Authorization", "Bearer " + a.solicitante()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1));
        // u1 y u2 siguen libres en ese horario.
        mvc.perform(get("/api/v1/unidades/disponibles").header("Authorization", "Bearer " + a.solicitante())
                        .param("desde", T10).param("hasta", T12))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void unaUnidadEnMantenimientoDa422() throws Exception {
        Entorno a = api.crearEntorno("rsm");
        String unidad = api.crearUnidad(a, "LAP-001");
        mvc.perform(patch("/api/v1/unidades/" + unidad + "/estado").header("Authorization", "Bearer " + a.encargado())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"MANTENIMIENTO\"}"))
                .andExpect(status().isOk());
        reservar(a.solicitante(), T10, T12, unidad).andExpect(status().isUnprocessableContent());
    }

    @Test
    void cancelarLiberaElRangoYLasReservasConsecutivasNoChocan() throws Exception {
        Entorno a = api.crearEntorno("rsc");
        String unidad = api.crearUnidad(a, "OSC-001");
        String reservaId = JsonPath.read(reservar(a.solicitante(), T10, T12, unidad)
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");

        reservar(a.solicitante(), T10, T12, unidad).andExpect(status().isConflict());
        // Rango [inicio, fin): una reserva que empieza donde termina la otra es válida.
        reservar(a.solicitante(), T12, T14, unidad).andExpect(status().isCreated());
        // disponibles refleja el cruce: ocupada de 11 a 13, libre de 14 en adelante.
        disponibles(a.solicitante(), "2030-01-01T11:00:00Z", "2030-01-01T13:00:00Z").andExpect(jsonPath("$.content.length()").value(0));
        disponibles(a.solicitante(), T14, "2030-01-01T16:00:00Z").andExpect(jsonPath("$.content.length()").value(1));

        mvc.perform(post("/api/v1/reservas/" + reservaId + "/cancelacion").header("Authorization", "Bearer " + a.solicitante()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("CANCELADA"))
                .andExpect(jsonPath("$.items[0].activo").value(false));
        mvc.perform(post("/api/v1/reservas/" + reservaId + "/cancelacion").header("Authorization", "Bearer " + a.solicitante()))
                .andExpect(status().isUnprocessableContent());

        reservar(a.solicitante(), T10, T12, unidad).andExpect(status().isCreated());
        assertThat(eventos.stream(ReservaCreada.class).filter(e -> e.reservaId().toString().equals(reservaId))).hasSize(1);
        assertThat(eventos.stream(ReservaCancelada.class).filter(e -> e.reservaId().toString().equals(reservaId))).hasSize(1);
    }

    @Test
    void visibilidadPorRolYPorOrganizacion() throws Exception {
        Entorno a = api.crearEntorno("rsv");
        Entorno b = api.crearEntorno("rsw");
        String otro = api.otroSolicitante(a, "otro@rsv.test");
        String unidad = api.crearUnidad(a, "V-1");
        String id = JsonPath.read(reservar(a.solicitante(), T10, T12, unidad)
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");

        mvc.perform(get("/api/v1/reservas/" + id).header("Authorization", "Bearer " + a.solicitante())).andExpect(status().isOk());
        mvc.perform(get("/api/v1/reservas/" + id).header("Authorization", "Bearer " + a.encargado())).andExpect(status().isOk());
        mvc.perform(get("/api/v1/reservas/" + id).header("Authorization", "Bearer " + a.admin())).andExpect(status().isOk());
        mvc.perform(get("/api/v1/reservas/" + id).header("Authorization", "Bearer " + otro)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/reservas/" + id).header("Authorization", "Bearer " + b.encargado())).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/reservas").header("Authorization", "Bearer " + otro))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(0));
        mvc.perform(get("/api/v1/reservas").header("Authorization", "Bearer " + a.encargado()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1));
        // El otro solicitante no puede cancelar la reserva ajena; el encargado sí.
        mvc.perform(post("/api/v1/reservas/" + id + "/cancelacion").header("Authorization", "Bearer " + otro))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/reservas/" + id + "/cancelacion").header("Authorization", "Bearer " + a.encargado()))
                .andExpect(status().isOk());
    }

    @Test
    void unCambioDeEstadoDeLaUnidadMarcaLaReservaParaRevision() throws Exception {
        Entorno a = api.crearEntorno("rsr");
        String unidad = api.crearUnidad(a, "R-1");
        String id = JsonPath.read(reservar(a.solicitante(), T10, T12, unidad)
                .andExpect(status().isCreated()).andExpect(jsonPath("$.items[0].requiereRevision").value(false))
                .andReturn().getResponse().getContentAsString(), "$.id");

        mvc.perform(patch("/api/v1/unidades/" + unidad + "/estado").header("Authorization", "Bearer " + a.encargado())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"FUERA_DE_SERVICIO\"}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/v1/reservas/" + id).header("Authorization", "Bearer " + a.solicitante()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].requiereRevision").value(true));
    }

    // ---- ayudas ----

    private ResultActions reservar(String token, String inicio, String fin, String... unidades) throws Exception {
        String ids = "\"" + String.join("\",\"", unidades) + "\"";
        return mvc.perform(post("/api/v1/reservas").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"unidadIds\":[" + ids + "],\"inicio\":\"" + inicio + "\",\"fin\":\"" + fin + "\"}"));
    }

    private ResultActions disponibles(String token, String desde, String hasta) throws Exception {
        return mvc.perform(get("/api/v1/unidades/disponibles").header("Authorization", "Bearer " + token)
                        .param("desde", desde).param("hasta", hasta))
                .andExpect(status().isOk());
    }
}
