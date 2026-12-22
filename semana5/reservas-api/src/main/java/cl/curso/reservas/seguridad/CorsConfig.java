package cl.curso.reservas.seguridad;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * CORS: qué páginas web (orígenes) pueden llamar a esta API desde el navegador.
 *
 * Origen = protocolo + host + puerto. La página corre con npm run dev (Vite, puerto 5500)
 * y la API en el 8080: son orígenes distintos, así que el navegador pregunta antes
 * (petición OPTIONS, "preflight") y solo deja pasar la respuesta si la API lo permite.
 *
 * Postman, Swagger y los tests no pasan por esto: CORS lo aplica el NAVEGADOR.
 *
 * Spring Security lo usa gracias a la línea .cors(Customizer.withDefaults()) de SeguridadConfig.
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // "localhost" y "127.0.0.1" son orígenes distintos para el navegador: se permiten ambos
        config.setAllowedOrigins(List.of("http://localhost:5500", "http://127.0.0.1:5500"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // Las cabeceras que la página puede enviar: el token y el tipo de cuerpo
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        // Para que JavaScript pueda leer la cabecera Location de un 201
        config.setExposedHeaders(List.of("Location"));

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", config);   // para todas las rutas
        return fuente;
    }
}
