package cl.curso.reservas.controlador;

import cl.curso.reservas.dto.ReservaRequest;
import cl.curso.reservas.dto.ReservaResponse;
import cl.curso.reservas.servicio.ReservaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

/**
 * Todos los endpoints exigen un token válido (SeguridadConfig: anyRequest().authenticated()).
 *   GET  /reservas                 -> 200 (filtros opcionales canchaId y fecha)
 *   GET  /reservas/mias            -> 200 con las reservas del usuario del token
 *   GET  /reservas/{id}            -> 200, o 404
 *   POST /reservas                 -> 201 a nombre del usuario del token (400, 409)
 *   POST /reservas/{id}/cancelar   -> 200, o 404
 */
@RestController
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService servicio;

    public ReservaController(ReservaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<ReservaResponse> listar(
            @RequestParam(required = false) Integer canchaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return servicio.listar(canchaId, fecha);
    }

    // TODO 4b: GET /reservas/mias -> las reservas del usuario del token.
    // Copia la forma de crear(): recibe @AuthenticationPrincipal Jwt token y usa
    // usuarioId(token). El servicio ya tiene el método que necesitas: listarPorUsuario.
    // Pregunta para pensar: ¿por qué es más seguro que GET /reservas?usuarioId=2?

    @GetMapping("/{id}")
    public ReservaResponse buscar(@PathVariable Integer id) {
        return servicio.buscar(id);
    }

    // TODO 1d: agrega @Valid antes de @RequestBody.
    @PostMapping
    public ResponseEntity<ReservaResponse> crear(@AuthenticationPrincipal Jwt token,
                                                 @RequestBody ReservaRequest req) {
        ReservaResponse creada = servicio.crear(usuarioId(token), req);
        return ResponseEntity.created(URI.create("/reservas/" + creada.id())).body(creada);
    }

    @PostMapping("/{id}/cancelar")
    public ReservaResponse cancelar(@PathVariable Integer id) {
        return servicio.cancelar(id);
    }

    /** El claim "uid" llega como número (Long): se convierte a Integer. */
    private Integer usuarioId(Jwt token) {
        Number uid = token.getClaim("uid");
        return uid.intValue();
    }
}
