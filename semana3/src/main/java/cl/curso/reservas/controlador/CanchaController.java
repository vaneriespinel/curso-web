package cl.curso.reservas.controlador;

// TODO 1d: clase CanchaController (@RestController, @RequestMapping("/canchas")) con:
//   GET  /canchas        -> 200 con la lista
//   GET  /canchas/{id}   -> 200, o 404 si no existe
//   POST /canchas        -> 201 con la cancha creada y la cabecera Location
//   PUT  /canchas/{id}   -> 200 con la cancha modificada, o 404 si no existe
// Modelo: UsuarioController.java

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
    public ResponseEntity<Cancha> buscar(@PathVariable Integer id) {
        return servicio.buscar(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Cancha> crear(@RequestBody CanchaRequest req) {
        Cancha creado = servicio.crear(req);
        return ResponseEntity.created(URI.create("/canchas/" + creado.getId())).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cancha> actualizar(
            @PathVariable Integer id,
            @RequestBody CanchaRequest req) {

        return servicio.actualizar(id, req)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}

