package com.puce.resourceloop.auditoria;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.puce.resourceloop.ApiHelper;
import com.puce.resourceloop.ApiHelper.Entorno;
import com.puce.resourceloop.IntegracionBaseTest;
import com.puce.resourceloop.usuarios.api.UsuariosApi;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Criterios de aceptación de la fase 5: cada operación deja evento, la tabla es inmutable y el rollback no deja rastro. */
class AuditoriaTest extends IntegracionBaseTest {

    private static final String T10 = "2030-03-01T10:00:00Z";
    private static final String T12 = "2030-03-01T12:00:00Z";

    @Autowired
    MockMvc mvc;
    @Autowired
    UsuariosApi usuariosApi;
    @Autowired
    JdbcTemplate jdbc;

    ApiHelper api;

    @BeforeEach
    void preparar() {
        usuariosApi.asegurarSuperAdmin(ApiHelper.SA_EMAIL, ApiHelper.SA_PASSWORD);
        api = new ApiHelper(mvc);
    }

    @Test
    void cadaOperacionDeLasFases2a4DejaUnEventoConActorAccionEntidadYFecha() throws Exception {
        Entorno a = operacionesCompletas("aud");

        String cuerpo = auditoria(a.admin(), "").andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        List<String> acciones = JsonPath.read(cuerpo, "$.content[*].accion");
        assertThat(acciones).contains("ESTADO_UNIDAD_CAMBIADO", "RESERVA_CREADA", "RESERVA_CANCELADA",
                "ENTREGA_REGISTRADA", "DEVOLUCION_REGISTRADA", "INCIDENCIA_REGISTRADA");
        List<String> actores = JsonPath.read(cuerpo, "$.content[*].actorId");
        List<String> entidades = JsonPath.read(cuerpo, "$.content[*].entidad");
        List<String> fechas = JsonPath.read(cuerpo, "$.content[*].fecha");
        assertThat(actores).doesNotContainNull();
        assertThat(entidades).doesNotContainNull();
        assertThat(fechas).doesNotContainNull();
        // Del más reciente al más antiguo.
        List<Instant> instantes = fechas.stream().map(Instant::parse).toList();
        assertThat(instantes).isSortedAccordingTo(java.util.Comparator.reverseOrder());

        // Filtros por entidad y por fechas.
        String soloReservas = auditoria(a.admin(), "?entidad=Reserva").andReturn().getResponse().getContentAsString();
        assertThat((List<String>) JsonPath.read(soloReservas, "$.content[*].entidad")).isNotEmpty().containsOnly("Reserva");
        auditoria(a.admin(), "?hasta=2000-01-01T00:00:00Z").andExpect(jsonPath("$.content.length()").value(0));
        auditoria(a.admin(), "?desde=2000-01-01T00:00:00Z").andExpect(jsonPath("$.content.length()").value(acciones.size()));
    }

    @Test
    void soloElAdminDeLaOrganizacionLaConsultaYNoVeEventosAjenos() throws Exception {
        Entorno a = operacionesCompletas("aua");
        Entorno b = api.crearEntorno("aub");

        auditoria(a.encargado(), "").andExpect(status().isForbidden());
        auditoria(a.solicitante(), "").andExpect(status().isForbidden());
        auditoria(b.admin(), "").andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void unUpdateOUnDeleteDirectoSobreLaTablaFalla() throws Exception {
        operacionesCompletas("aui");
        assertThat(jdbc.queryForObject("select count(*) from evento_auditoria", Integer.class)).isPositive();

        assertThatThrownBy(() -> jdbc.update("update evento_auditoria set accion = 'MANIPULADO'"))
                .hasMessageContaining("inmutable");
        assertThatThrownBy(() -> jdbc.update("delete from evento_auditoria"))
                .hasMessageContaining("inmutable");
    }

    @Test
    void siLaOperacionSeRevierteNoQuedaEvento() throws Exception {
        Entorno a = api.crearEntorno("aur");
        String u1 = api.crearUnidad(a, "RB-1");
        String u2 = api.crearUnidad(a, "RB-2");
        reservar(a, u2).andExpect(status().isCreated());

        // La reserva de u1 + u2 choca en u2 y se revierte entera: solo queda el evento de la primera.
        reservar(a, u1, u2).andExpect(status().isConflict());

        String cuerpo = auditoria(a.admin(), "?entidad=Reserva").andReturn().getResponse().getContentAsString();
        assertThat((List<String>) JsonPath.read(cuerpo, "$.content[*].accion")).containsExactly("RESERVA_CREADA");
    }

    // ---- ayudas ----

    /** Crea una reserva, la entrega, devuelve un item, registra una incidencia y cancela otra reserva. */
    private Entorno operacionesCompletas(String prefijo) throws Exception {
        Entorno a = api.crearEntorno(prefijo);
        String u1 = api.crearUnidad(a, "U-1");
        String u2 = api.crearUnidad(a, "U-2");
        String u3 = api.crearUnidad(a, "U-3");

        String reservaId = JsonPath.read(reservar(a, u1, u2).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");
        String prestamoId = JsonPath.read(mvc.perform(post("/api/v1/reservas/" + reservaId + "/entrega")
                        .header("Authorization", "Bearer " + a.encargado()))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
        mvc.perform(post("/api/v1/prestamos/" + prestamoId + "/devoluciones").header("Authorization", "Bearer " + a.encargado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"unidadId\":\"" + u1 + "\",\"condicion\":\"OK\"}]}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/incidencias").header("Authorization", "Bearer " + a.encargado())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"unidadId\":\"" + u2 + "\",\"descripcion\":\"Pantalla rota\"}"))
                .andExpect(status().isCreated());

        String otra = JsonPath.read(reservar(a, u3).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");
        mvc.perform(post("/api/v1/reservas/" + otra + "/cancelacion").header("Authorization", "Bearer " + a.solicitante()))
                .andExpect(status().isOk());
        return a;
    }

    private ResultActions reservar(Entorno a, String... unidades) throws Exception {
        String ids = "\"" + String.join("\",\"", unidades) + "\"";
        return mvc.perform(post("/api/v1/reservas").header("Authorization", "Bearer " + a.solicitante())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"unidadIds\":[" + ids + "],\"inicio\":\"" + T10 + "\",\"fin\":\"" + T12 + "\"}"));
    }

    private ResultActions auditoria(String token, String query) throws Exception {
        return mvc.perform(get("/api/v1/auditoria" + query).header("Authorization", "Bearer " + token));
    }
}
