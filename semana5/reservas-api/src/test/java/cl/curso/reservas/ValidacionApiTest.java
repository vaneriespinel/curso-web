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

/** Datos inválidos -> 400 con el detalle por campo (TODO 1 y TODO 2). NO MODIFICAR. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ValidacionApiTest extends ApiTestBase {

    @Test
    void canchaConPrecioNegativoDa400() throws Exception {
        mvc.perform(post("/canchas").header("Authorization", token(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "Tenis 3", "deporte": "TENIS", "precioHora": -100}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.precioHora").exists());
    }

    @Test
    void canchaSinNombreDa400() throws Exception {
        mvc.perform(post("/canchas").header("Authorization", token(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "", "deporte": "TENIS", "precioHora": 16000}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").exists());
    }

    @Test
    void canchaConDeporteInvalidoDa400() throws Exception {
        mvc.perform(put("/canchas/3").header("Authorization", token(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "Tenis 1", "deporte": "CURLING", "precioHora": 15000}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.deporte").exists());
    }

    @Test
    void reservaSinFechaDa400() throws Exception {
        mvc.perform(post("/reservas").header("Authorization", token(USUARIO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"canchaId": 6, "horaInicio": "18:00", "horaFin": "19:00"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.fecha").exists());
    }

    @Test
    void reservaQueTerminaAntesDeEmpezarDa400() throws Exception {
        mvc.perform(post("/reservas").header("Authorization", token(USUARIO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"canchaId": 6, "fecha": "2026-12-10", "horaInicio": "19:00", "horaFin": "18:00"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").exists());
    }
}
