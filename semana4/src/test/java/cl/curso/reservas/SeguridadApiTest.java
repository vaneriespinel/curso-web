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

/** Quién puede hacer qué (TODO 4). NO MODIFICAR. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SeguridadApiTest extends ApiTestBase {

    private static final String CANCHA_NUEVA = """
            {"nombre": "Tenis 3", "deporte": "TENIS", "precioHora": 16000}
            """;

    @Test
    void lasCanchasSonPublicas() throws Exception {
        mvc.perform(get("/canchas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)));
    }

    @Test
    void crearCanchaSinTokenDa401() throws Exception {
        mvc.perform(post("/canchas").contentType(MediaType.APPLICATION_JSON).content(CANCHA_NUEVA))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void crearCanchaComoUsuarioComunDa403() throws Exception {
        mvc.perform(post("/canchas").header("Authorization", token(USUARIO))
                        .contentType(MediaType.APPLICATION_JSON).content(CANCHA_NUEVA))
                .andExpect(status().isForbidden());
    }

    @Test
    void crearCanchaComoAdminDa201() throws Exception {
        mvc.perform(post("/canchas").header("Authorization", token(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content(CANCHA_NUEVA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.activa").value(true));
    }

    @Test
    void modificarCanchaComoUsuarioComunDa403() throws Exception {
        mvc.perform(put("/canchas/3").header("Authorization", token(USUARIO))
                        .contentType(MediaType.APPLICATION_JSON).content(CANCHA_NUEVA))
                .andExpect(status().isForbidden());
    }

    @Test
    void lasReservasExigenToken() throws Exception {
        mvc.perform(get("/reservas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unTokenFalsoDa401() throws Exception {
        mvc.perform(get("/reservas").header("Authorization", "Bearer esto.no.es-un-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void laListaDeUsuariosEsSoloParaAdmin() throws Exception {
        mvc.perform(get("/usuarios").header("Authorization", token(USUARIO)))
                .andExpect(status().isForbidden());

        mvc.perform(get("/usuarios").header("Authorization", token(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(7)))
                .andExpect(jsonPath("$[0].passwordHash").doesNotExist());
    }
}
