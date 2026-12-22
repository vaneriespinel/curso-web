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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de /usuarios. NO MODIFICAR.
 *
 * Usan la base "reservas" de la semana 2. Antes de ejecutarlas, en pgAdmin:
 *   1. ejecuta esquema.sql
 *   2. ejecuta datos_prueba.sql
 * @Transactional deshace todo lo que hace cada test: tus datos no cambian.
 *
 * Estas pruebas deben pasar desde el primer día: si fallan, revisa la conexión
 * en application.properties (contraseña) y que la base tenga los datos de prueba.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UsuarioApiTest {

    @Autowired
    MockMvc mvc;   // simula peticiones HTTP sin levantar un servidor real

    @Test
    void listaLosSieteUsuariosDePrueba() throws Exception {
        mvc.perform(get("/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(7)))
                .andExpect(jsonPath("$[0].email").value("ana@mail.cl"));
    }

    @Test
    void buscaUnUsuarioPorId() throws Exception {
        mvc.perform(get("/usuarios/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.email").value("luis@mail.cl"));
    }

    @Test
    void usuarioInexistenteDa404() throws Exception {
        mvc.perform(get("/usuarios/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creaUnUsuarioYResponde201() throws Exception {
        mvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "Ivan Mora", "email": "ivan@mail.cl", "telefono": "+56988888888"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("ivan@mail.cl"));
    }

    @Test
    void emailRepetidoDa409() throws Exception {
        mvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "Otra Ana", "email": "ana@mail.cl"}
                                """))
                .andExpect(status().isConflict());
    }
}
