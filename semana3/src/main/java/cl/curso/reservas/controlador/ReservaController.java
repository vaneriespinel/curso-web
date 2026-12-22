package cl.curso.reservas.controlador;

// TODO 2d: clase ReservaController (@RestController, @RequestMapping("/reservas")) con:
//   GET  /reservas                        -> 200 con la lista
//   GET  /reservas?canchaId=3&fecha=...   -> 200 con la lista filtrada (filtros opcionales)
//   GET  /reservas/{id}                   -> 200, o 404
//   POST /reservas                        -> 201 con la reserva creada y Location (400 si cancha o usuario no existen)
//   POST /reservas/{id}/cancelar          -> 200 con la reserva cancelada, o 404
// Para recibir la fecha como parámetro:
//   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha

import cl.curso.reservas.dto.ReservaRequest;
import cl.curso.reservas.dto.ReservaResponse;
import cl.curso.reservas.servicio.ReservaService;

import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.time.LocalDate;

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
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {

        return servicio.listar(canchaId, fecha);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservaResponse> buscar(@PathVariable Integer id) {

        return servicio.buscar(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ReservaResponse> crear(@RequestBody ReservaRequest req) {

        ReservaResponse creada = servicio.crear(req);

        return ResponseEntity
            .created(URI.create("/reservas/" + creada.id()))
            .body(creada);
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<ReservaResponse> cancelar(@PathVariable Integer id) {

        return servicio.cancelar(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}