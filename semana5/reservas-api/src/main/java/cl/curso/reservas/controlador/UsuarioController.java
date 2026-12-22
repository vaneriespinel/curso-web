package cl.curso.reservas.controlador;

import cl.curso.reservas.dto.ReservaResponse;
import cl.curso.reservas.dto.UsuarioResponse;
import cl.curso.reservas.servicio.ReservaService;
import cl.curso.reservas.servicio.UsuarioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Solo para ADMIN (lo decide SeguridadConfig, no esta clase):
 *   GET /usuarios                 -> 200 con la lista
 *   GET /usuarios/{id}            -> 200, o 404
 *   GET /usuarios/{id}/reservas   -> 200 con sus reservas, o 404
 * Para crear usuarios: POST /auth/registro.
 */
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService servicio;
    private final ReservaService reservas;

    public UsuarioController(UsuarioService servicio, ReservaService reservas) {
        this.servicio = servicio;
        this.reservas = reservas;
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return servicio.listar();
    }

    // Ya no hace falta map(ok).orElse(notFound): si no existe, el servicio lanza
    // RecursoNoEncontradoException y ManejadorErrores responde 404.
    @GetMapping("/{id}")
    public UsuarioResponse buscar(@PathVariable Integer id) {
        return servicio.buscar(id);
    }

    @GetMapping("/{id}/reservas")
    public List<ReservaResponse> reservasDelUsuario(@PathVariable Integer id) {
        return reservas.listarPorUsuario(id);
    }
}
