package cl.curso.reservas.seguridad;

import cl.curso.reservas.modelo.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Fabrica los tokens JWT.
 *
 * Un JWT tiene tres partes separadas por puntos:  cabecera.datos.firma
 * Los "datos" (claims) NO están cifrados: cualquiera puede leerlos en jwt.io.
 * Lo que los protege es la FIRMA: si alguien cambia un dato, la firma deja de calzar
 * y el servidor rechaza el token. Por eso nunca se pone una contraseña en un token.
 */
@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final long minutosValidez;

    public TokenService(JwtEncoder encoder, @Value("${app.jwt.minutos-validez}") long minutosValidez) {
        this.encoder = encoder;
        this.minutosValidez = minutosValidez;
    }

    public String generar(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .issuer("reservas-api")                                  // quién lo emitió
                .issuedAt(ahora)                                         // cuándo
                .expiresAt(ahora.plus(minutosValidez, ChronoUnit.MINUTES)) // hasta cuándo sirve
                .subject(usuario.getEmail())                             // de quién es
                .claim("uid", usuario.getId())                           // su id, para no buscarlo cada vez
                .claim("roles", List.of(usuario.getRol()))               // sus roles
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(cabecera, datos)).getTokenValue();
    }

    public long segundosValidez() {
        return minutosValidez * 60;
    }
}
