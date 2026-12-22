package cl.curso.reservas.seguridad;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
// import org.springframework.http.HttpMethod;   // la necesitarás en el TODO 4a
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Configuración de seguridad.
 *
 * Cómo funciona una petición protegida:
 *   1. El cliente hace login (POST /auth/login) y recibe un token JWT.
 *   2. En cada petición envía:  Authorization: Bearer <token>
 *   3. Spring revisa la firma y la fecha de expiración del token ANTES de llegar al controlador.
 *   4. Si el token es válido, compara el rol con las reglas de abajo.
 *        sin token o token inválido -> 401 Unauthorized ("¿quién eres?")
 *        token válido pero sin el rol -> 403 Forbidden    ("sé quién eres, pero no puedes")
 */
@Configuration
public class SeguridadConfig {

    @Value("${app.jwt.secreto}")
    private String secreto;

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http) throws Exception {
        http
            // CSRF protege formularios con cookies de sesión. Con tokens en la cabecera no aplica.
            .csrf(csrf -> csrf.disable())
            // Sin sesiones en el servidor: cada petición trae su token (STATELESS).
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Las reglas se revisan EN ORDEN: gana la primera que calza.
            .authorizeHttpRequests(reglas -> reglas
                // Públicas: login, registro, documentación y la página de errores
                .requestMatchers("/auth/**", "/error").permitAll()
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                // TODO 4a: agrega aquí, en este orden, tres reglas:
                //   1. GET a "/canchas" y "/canchas/**": cualquiera   (requestMatchers(HttpMethod.GET, ...).permitAll())
                //   2. Cualquier otro método a "/canchas" y "/canchas/**": solo ADMIN   (.hasRole("ADMIN"))
                //   3. "/usuarios" y "/usuarios/**": solo ADMIN
                // El ORDEN importa: Spring usa la primera regla que calza. ¿Qué pasaría si la 2 fuera antes que la 1?
                // Todo lo demás (reservas) exige estar autenticado
                .anyRequest().authenticated())
            // Activa la validación de tokens JWT en la cabecera Authorization
            .oauth2ResourceServer(o -> o.jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorRoles())));
        return http.build();
    }

    /** BCrypt: transforma la contraseña en un hash lento de calcular y con "sal" aleatoria. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Firma tokens nuevos (lo usa TokenService al hacer login). */
    @Bean
    public JwtEncoder jwtEncoder() {
        return NimbusJwtEncoder.withSecretKey(clave()).build();
    }

    /** Revisa la firma de los tokens que llegan en cada petición. */
    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(clave()).macAlgorithm(MacAlgorithm.HS256).build();
    }

    /**
     * El token trae "roles": ["ADMIN"]. Spring Security espera "ROLE_ADMIN"
     * para que funcione hasRole("ADMIN"): este convertidor agrega el prefijo.
     */
    private JwtAuthenticationConverter convertidorRoles() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(roles);
        return convertidor;
    }

    private SecretKey clave() {
        return new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }
}
