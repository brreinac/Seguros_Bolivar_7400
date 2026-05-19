package com.segurosbolivar.polizas.controller;

import com.segurosbolivar.polizas.entity.EstadoPoliza;
import com.segurosbolivar.polizas.entity.TipoPoliza;
import com.segurosbolivar.polizas.repository.PolizaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PolizaControllerIntegrationTest {

    private static final String API_KEY = "123456";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PolizaRepository polizaRepository;

    @Test
    void debeResponderUnauthorizedSiNoTieneApiKey() throws Exception {
        mockMvc.perform(get("/polizas"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void debeListarPolizasConFiltros() throws Exception {
        mockMvc.perform(get("/polizas")
                        .header("x-api-key", API_KEY)
                        .param("tipo", "COLECTIVA")
                        .param("estado", "ACTIVA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$[0].tipo").value("COLECTIVA"));
    }

    @Test
    void debeObtenerRiesgosDePoliza() throws Exception {
        Long polizaId = polizaRepository.findAll()
                .stream()
                .filter(poliza -> TipoPoliza.COLECTIVA == poliza.getTipo())
                .findFirst()
                .orElseThrow()
                .getId();

        mockMvc.perform(get("/polizas/{id}/riesgos", polizaId)
                        .header("x-api-key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(1)));
    }

    @Test
    void debeAgregarRiesgoSoloAPolizaColectiva() throws Exception {
        Long polizaId = polizaRepository.findAll()
                .stream()
                .filter(poliza -> TipoPoliza.COLECTIVA == poliza.getTipo())
                .findFirst()
                .orElseThrow()
                .getId();

        String body = """
                {
                  "tipo": "HOGAR",
                  "descripcion": "Edificio administrativo",
                  "valorAsegurado": 98000000.00,
                  "tasaPrima": 0.011500
                }
                """;

        mockMvc.perform(post("/polizas/{id}/riesgos", polizaId)
                        .header("x-api-key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"))
                .andExpect(jsonPath("$.tipo").value("HOGAR"));
    }

    @Test
    void debeRechazarRiesgoEnPolizaIndividual() throws Exception {
        Long polizaId = polizaRepository.findAll()
                .stream()
                .filter(poliza -> TipoPoliza.INDIVIDUAL == poliza.getTipo())
                .findFirst()
                .orElseThrow()
                .getId();

        String body = """
                {
                  "tipo": "HOGAR",
                  "descripcion": "Segundo riesgo",
                  "valorAsegurado": 25000000.00,
                  "tasaPrima": 0.010000
                }
                """;

        mockMvc.perform(post("/polizas/{id}/riesgos", polizaId)
                        .header("x-api-key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("POLICY_TYPE_NOT_ALLOWED"));
    }

    @Test
    void noDebeRenovarPolizaCancelada() throws Exception {
        Long polizaId = polizaRepository.findAll()
                .stream()
                .filter(poliza -> EstadoPoliza.ACTIVA == poliza.getEstado())
                .findFirst()
                .orElseThrow()
                .getId();

        mockMvc.perform(post("/polizas/{id}/cancelar", polizaId)
                        .header("x-api-key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));

        mockMvc.perform(post("/polizas/{id}/renovar", polizaId)
                        .header("x-api-key", API_KEY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("POLICY_CANCELLED"));
    }

    @Test
    void debeRegistrarEventoCoreMock() throws Exception {
        String body = """
                {
                  "evento": "ACTUALIZACION",
                  "polizaId": 555
                }
                """;

        mockMvc.perform(post("/core-mock/evento")
                        .header("x-api-key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ENVIADO"))
                .andExpect(jsonPath("$.polizaId").value(555));
    }
}
