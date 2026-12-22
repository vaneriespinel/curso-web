package cl.curso.reservas.controlador;

import cl.curso.reservas.dto.CanchaRequest;
import cl.curso.reservas.modelo.Cancha;
import cl.curso.reservas.servicio.CanchaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 *   GET  /canchas        -> público
 *   GET  /canchas/{id}   -> público (404 si no existe)
 *   POST /canchas        -> solo ADMIN (400 si los datos son inválidos)
 *   PUT  /canchas/{id}   -> solo ADMIN (400, 404)
 */
@RestController
@RequestMapping("/canchas")
public class CanchaController {

    private final CanchaService servicio;

    public CanchaController(CanchaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Cancha> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Cancha buscar(@PathVariable Integer id) {
        return servicio.buscar(id);
    }

    // TODO 1c: agrega @Valid antes de @RequestBody en crear y en actualizar.
    // Sin @Valid, Spring ignora las anotaciones de CanchaRequest. Modelo: AuthController.
    @PostMapping
    public ResponseEntity<Cancha> crear(@RequestBody CanchaRequest req) {
        Cancha creada = servicio.crear(req);
        return ResponseEntity.created(URI.create("/canchas/" + creada.getId())).body(creada);
    }

    @PutMapping("/{id}")
    public Cancha actualizar(@PathVariable Integer id, @RequestBody CanchaRequest req) {
        return servicio.actualizar(id, req);
    }
}
