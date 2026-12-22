package cl.curso.reservas;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de /reservas (TODO 2). NO MODIFICAR.
 * Requieren esquema.sql y datos_prueba.sql de la semana 2 recién cargados.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReservaApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void listaTodasLasReservas() throws Exception {
        mvc.perform(get("/reservas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(23)))
                .andExpect(jsonPath("$[0].fecha").value("2026-10-03"));   // la más antigua primero
    }

    @Test
    void buscaUnaReservaConSusDatos() throws Exception {
        mvc.perform(get("/reservas/9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(9))
                .andExpect(jsonPath("$.canchaId").value(1))
                .andExpect(jsonPath("$.usuarioId").value(1))
                .andExpect(jsonPath("$.fecha").value("2026-11-02"))
                .andExpect(jsonPath("$.horaInicio", startsWith("10:00")))
                .andExpect(jsonPath("$.horaFin", startsWith("11:00")))
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"));
    }

    @Test
    void reservaInexistenteDa404() throws Exception {
        mvc.perform(get("/reservas/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void filtraPorCanchaYFecha() throws Exception {
        mvc.perform(get("/reservas").param("canchaId", "3").param("fecha", "2026-11-06"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(13))     // ordenadas por hora de inicio
                .andExpect(jsonPath("$[1].id").value(14));
    }

    @Test
    void creaUnaReservaConfirmadaYResponde201() throws Exception {
        mvc.perform(post("/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"canchaId": 6, "usuarioId": 7, "fecha": "2026-11-25",
                                 "horaInicio": "18:00", "horaFin": "19:00"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.canchaId").value(6))
                .andExpect(jsonPath("$.usuarioId").value(7))
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"));
    }

    @Test
    void crearConCanchaInexistenteDa400() throws Exception {
        mvc.perform(post("/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"canchaId": 999, "usuarioId": 1, "fecha": "2026-11-25",
                                 "horaInicio": "18:00", "horaFin": "19:00"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void crearConUsuarioInexistenteDa400() throws Exception {
        mvc.perform(post("/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"canchaId": 1, "usuarioId": 999, "fecha": "2026-11-25",
                                 "horaInicio": "18:00", "horaFin": "19:00"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cancelarCambiaElEstado() throws Exception {
        mvc.perform(post("/reservas/9/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));

        mvc.perform(get("/reservas/9"))
                .andExpect(jsonPath("$.estado").value("CANCELADA"));
    }

    @Test
    void cancelarReservaInexistenteDa404() throws Exception {
        mvc.perform(post("/reservas/999/cancelar"))
                .andExpect(status().isNotFound());
    }
}
