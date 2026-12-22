package cl.curso.reservas.servicio;

// TODO 1c: clase CanchaService (@Service) con:
//   List<Cancha> listar()                                   ordenadas por id
//   Optional<Cancha> buscar(Integer id)
//   Cancha crear(CanchaRequest req)                         si req.activa() es null, queda true
//   Optional<Cancha> actualizar(Integer id, CanchaRequest req)
// Modelo: UsuarioService.java (y LibroService.actualizar en biblioteca-api).
import cl.curso.reservas.dto.CanchaRequest;
import cl.curso.reservas.modelo.Cancha;
import cl.curso.reservas.repositorio.CanchaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class CanchaService {

    private final CanchaRepository canchas;

    public CanchaService(CanchaRepository canchas) {
        this.canchas = canchas;
    }

    @Transactional(readOnly = true)
    public List<Cancha> listar() {
        return canchas.findAll(Sort.by("id"));
    }

    @Transactional(readOnly = true)
    public Optional<Cancha> buscar(Integer id) {
        return canchas.findById(id);
    }

    @Transactional
    public Cancha crear(CanchaRequest req) {
        validar(req);
        Cancha nueva = new Cancha(req.nombre(), req.deporte(), req.precioHora());
        // activa es opcional: si no viene, la cancha queda activa
        nueva.setActiva(req.activa() == null || req.activa());
        return canchas.save(nueva);
    }

    @Transactional
    public Optional<Cancha> actualizar(Integer id, CanchaRequest req) {
        return canchas.findById(id).map(cancha -> {
            validar(req);
            cancha.setNombre(req.nombre());
            cancha.setDeporte(req.deporte());
            cancha.setPrecioHora(req.precioHora());
            // si activa no viene, no se cambia
            if (req.activa() != null) {
                cancha.setActiva(req.activa());
            }
            return canchas.save(cancha);
        });
    }

    private void validar(CanchaRequest req) {
        if (req.nombre() == null || req.deporte() == null || req.precioHora() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "nombre, deporte y precio por hora son obligatorios");
        }
    }
}
