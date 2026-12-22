package cl.curso.reservas;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Reglas de las reservas (TODO 3 y TODO 4). NO MODIFICAR. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReservaApiTest extends ApiTestBase {

    @Test
    void reservaQueSeSolapaDa409() throws Exception {
        // Tenis 1 (cancha 3) ya tiene la reserva 14 el 2026-11-06 de 10:00 a 11:00
        mvc.perform(post("/reservas").header("Authorization", token(USUARIO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"canchaId": 3, "fecha": "2026-11-06", "horaInicio": "10:30", "horaFin": "11:30"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void reservaQueEmpiezaJustoCuandoTerminaOtraSeAcepta() throws Exception {
        // Básquetbol 1 (cancha 6) tiene la reserva 6 el 2026-10-15 de 17:00 a 19:00
        mvc.perform(post("/reservas").header("Authorization", token(USUARIO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"canchaId": 6, "fecha": "2026-10-15", "horaInicio": "19:00", "horaFin": "20:00"}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void unaReservaCanceladaNoBloqueaElHorario() throws Exception {
        // Pádel 1 (cancha 5): la reserva 16 del 2026-11-09 de 18:00 a 19:00 está CANCELADA
        mvc.perform(post("/reservas").header("Authorization", token(USUARIO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"canchaId": 5, "fecha": "2026-11-09", "horaInicio": "18:00", "horaFin": "19:00"}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void laReservaQuedaANombreDelUsuarioDelToken() throws Exception {
        mvc.perform(post("/reservas").header("Authorization", token(USUARIO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"canchaId": 6, "fecha": "2026-12-10", "horaInicio": "18:00", "horaFin": "19:00"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.usuarioId").value(2))
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"));
    }

    @Test
    void misReservasTraeSoloLasDelUsuarioDelToken() throws Exception {
        mvc.perform(get("/reservas/mias").header("Authorization", token(USUARIO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[*].usuarioId", everyItem(is(2))));
    }

    @Test
    void reservaInexistenteDa404ConProblemDetail() throws Exception {
        mvc.perform(get("/reservas/999").header("Authorization", token(USUARIO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void reservarUnaCanchaQueNoExisteDa400() throws Exception {
        mvc.perform(post("/reservas").header("Authorization", token(USUARIO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"canchaId": 999, "fecha": "2026-12-10", "horaInicio": "18:00", "horaFin": "19:00"}
                                """))
                .andExpect(status().isBadRequest());
    }
}
