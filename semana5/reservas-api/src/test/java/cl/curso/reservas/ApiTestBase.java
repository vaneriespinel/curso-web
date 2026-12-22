package cl.curso.reservas;

import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Base común de las pruebas. NO MODIFICAR.
 *
 * Antes de ejecutar las pruebas, en pgAdmin (base "reservas"):
 *   1. sql/esquema.sql   2. sql/datos_prueba.sql   3. sql/semana4_seguridad.sql
 * Cada prueba deshace sus cambios al terminar (@Transactional).
 */
abstract class ApiTestBase {

    static final String ADMIN = "ana@mail.cl";     // rol ADMIN, usuario 1
    static final String USUARIO = "luis@mail.cl";  // rol USER, usuario 2
    static final String CLAVE = "clave123";

    @Autowired
    MockMvc mvc;

    /** Hace login de verdad y devuelve la cabecera lista para usar: "Bearer eyJ..." */
    String token(String email) throws Exception {
        String json = mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "password": "%s"}
                                """.formatted(email, CLAVE)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(json, "$.token");
        return "Bearer " + token;
    }
}
