package cl.curso.reservas.controlador;

import cl.curso.reservas.dto.UsuarioRequest;
import cl.curso.reservas.modelo.Usuario;
import cl.curso.reservas.servicio.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Endpoints de usuarios:
 *   GET  /usuarios        -> 200 con la lista
 *   GET  /usuarios/{id}   -> 200 con el usuario, o 404
 *   POST /usuarios        -> 201 con el usuario creado (400 si faltan datos, 409 si el email existe)
 */
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Usuario> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscar(@PathVariable Integer id) {
        return servicio.buscar(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Usuario> crear(@RequestBody UsuarioRequest req) {
        Usuario creado = servicio.crear(req);
        return ResponseEntity.created(URI.create("/usuarios/" + creado.getId())).body(creado);
    }
}
