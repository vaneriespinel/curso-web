package cl.curso.reservas;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de /canchas (TODO 1). NO MODIFICAR.
 * Requieren esquema.sql y datos_prueba.sql de la semana 2 recién cargados.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CanchaApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void listaLasSeisCanchasOrdenadasPorId() throws Exception {
        mvc.perform(get("/canchas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[5].deporte").value("BASQUETBOL"));
    }

    @Test
    void buscaUnaCanchaConTodosSusCampos() throws Exception {
        mvc.perform(get("/canchas/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.deporte").value("TENIS"))
                .andExpect(jsonPath("$.precioHora").value(15000))
                .andExpect(jsonPath("$.activa").value(false));
    }

    @Test
    void canchaInexistenteDa404() throws Exception {
        mvc.perform(get("/canchas/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creaUnaCanchaActivaPorDefectoYResponde201() throws Exception {
        mvc.perform(post("/canchas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "Tenis 3", "deporte": "TENIS", "precioHora": 16000}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.precioHora").value(16000))
                .andExpect(jsonPath("$.activa").value(true));
    }

    @Test
    void modificaUnaCancha() throws Exception {
        mvc.perform(put("/canchas/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "Tenis Central", "deporte": "TENIS", "precioHora": 17000, "activa": true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.nombre").value("Tenis Central"))
                .andExpect(jsonPath("$.precioHora").value(17000));

        // El cambio quedó guardado
        mvc.perform(get("/canchas/3"))
                .andExpect(jsonPath("$.precioHora").value(17000));
    }

    @Test
    void modificarCanchaInexistenteDa404() throws Exception {
        mvc.perform(put("/canchas/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "No existe", "deporte": "TENIS", "precioHora": 10000}
                                """))
                .andExpect(status().isNotFound());
    }
}
