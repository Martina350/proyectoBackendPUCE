package com.puce.resourceloop;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Ayudas de las pruebas de integración: login y armado de una organización lista para usar. */
public class ApiHelper {

    public static final String SA_EMAIL = "superadmin@test.local";
    public static final String SA_PASSWORD = "superadmin-pass-1";
    public static final String PASSWORD = "clave-segura-1";

    /** Organización con admin, encargado, solicitante, una sede y un tipo de equipo. */
    public record Entorno(String codigo, String admin, String encargado, String solicitante, String sedeId, String tipoId) {
    }

    private final MockMvc mvc;

    public ApiHelper(MockMvc mvc) {
        this.mvc = mvc;
    }

    public Entorno crearEntorno(String prefijo) throws Exception {
        String sa = login(null, SA_EMAIL, SA_PASSWORD);
        String codigo = prefijo + Long.toString(System.nanoTime(), 36);
        String orgBody = crear("/api/v1/organizaciones", sa, "{\"codigo\":\"" + codigo + "\",\"nombre\":\"Org " + codigo + "\"}");
        String orgId = JsonPath.read(orgBody, "$.id");
        crear("/api/v1/usuarios", sa, usuario("admin@" + prefijo + ".test", "ADMIN_ORG", orgId));
        String admin = login(codigo, "admin@" + prefijo + ".test", PASSWORD);
        crear("/api/v1/usuarios", admin, usuario("encargado@" + prefijo + ".test", "ENCARGADO", null));
        crear("/api/v1/usuarios", admin, usuario("solicitante@" + prefijo + ".test", "SOLICITANTE", null));
        String sedeId = JsonPath.read(crear("/api/v1/sedes", admin, "{\"nombre\":\"Matriz\"}"), "$.id");
        String tipoId = JsonPath.read(crear("/api/v1/tipos-equipo", admin, "{\"nombre\":\"Equipo\"}"), "$.id");
        return new Entorno(codigo, admin, login(codigo, "encargado@" + prefijo + ".test", PASSWORD),
                login(codigo, "solicitante@" + prefijo + ".test", PASSWORD), sedeId, tipoId);
    }

    /** Crea otro SOLICITANTE en la organización y devuelve su token. */
    public String otroSolicitante(Entorno e, String email) throws Exception {
        crear("/api/v1/usuarios", e.admin(), usuario(email, "SOLICITANTE", null));
        return login(e.codigo(), email, PASSWORD);
    }

    public String crearUnidad(Entorno e, String codigo) throws Exception {
        return JsonPath.read(crear("/api/v1/unidades", e.encargado(),
                "{\"codigo\":\"" + codigo + "\",\"tipoEquipoId\":\"" + e.tipoId() + "\",\"sedeId\":\"" + e.sedeId() + "\"}"), "$.id");
    }

    /** Hace un POST autenticado que debe responder 201 y devuelve el cuerpo. */
    public String crear(String url, String token, String body) throws Exception {
        return mvc.perform(post(url).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
    }

    public String login(String codigo, String email, String password) throws Exception {
        String org = codigo == null ? "" : "\"codigoOrganizacion\":\"" + codigo + "\",";
        String body = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{" + org + "\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    public static String usuario(String email, String rol, String orgId) {
        String org = orgId == null ? "" : ",\"organizacionId\":\"" + orgId + "\"";
        return "{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\",\"rol\":\"" + rol + "\"" + org + "}";
    }
}
