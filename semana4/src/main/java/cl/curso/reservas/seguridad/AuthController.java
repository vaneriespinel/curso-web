package cl.curso.reservas.seguridad;

import cl.curso.reservas.dto.LoginRequest;
import cl.curso.reservas.dto.LoginResponse;
import cl.curso.reservas.dto.RegistroRequest;
import cl.curso.reservas.dto.UsuarioResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Endpoints públicos (ver SeguridadConfig: "/auth/**" es permitAll):
 *   POST /auth/registro  -> 201 con el usuario creado (400 datos inválidos, 409 email repetido)
 *   POST /auth/login     -> 200 con el token          (401 si el email o la contraseña no calzan)
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService servicio;

    public AuthController(AuthService servicio) {
        this.servicio = servicio;
    }

    // @Valid: antes de entrar al método, Spring revisa las anotaciones de RegistroRequest.
    // Si alguna falla, lanza MethodArgumentNotValidException y ManejadorErrores responde 400.
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest req) {
        UsuarioResponse creado = servicio.registrar(req);
        return ResponseEntity.created(URI.create("/usuarios/" + creado.id())).body(creado);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return servicio.login(req);
    }
}
