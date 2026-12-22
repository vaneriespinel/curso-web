package cl.curso.reservas.seguridad;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger: documentación interactiva generada a partir de los controladores.
 *   http://localhost:8080/swagger-ui.html
 * Este bean agrega el botón "Authorize": se pega ahí el token del login
 * y Swagger lo envía en la cabecera Authorization de cada petición.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentacion() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de reservas de canchas")
                        .version("1.0")
                        .description("Curso de sistemas web. Para los endpoints protegidos: "
                                + "POST /auth/login, copia el token y pégalo en Authorize."))
                .components(new Components().addSecuritySchemes("token",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("token"));
    }
}
