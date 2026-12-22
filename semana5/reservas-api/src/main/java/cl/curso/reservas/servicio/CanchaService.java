package cl.curso.reservas.servicio;

import cl.curso.reservas.dto.CanchaRequest;
import cl.curso.reservas.error.RecursoNoEncontradoException;
import cl.curso.reservas.modelo.Cancha;
import cl.curso.reservas.repositorio.CanchaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Desde la semana 4, buscar y actualizar ya no devuelven Optional:
 * si la cancha no existe lanzan RecursoNoEncontradoException y ManejadorErrores
 * responde 404. El controlador queda más simple.
 */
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
    public Cancha buscar(Integer id) {
        return canchas.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la cancha " + id));
    }

    @Transactional
    public Cancha crear(CanchaRequest req) {
        Cancha cancha = new Cancha(req.nombre(), req.deporte(), req.precioHora());
        if (req.activa() != null) {
            cancha.setActiva(req.activa());
        }
        return canchas.save(cancha);
    }

    @Transactional
    public Cancha actualizar(Integer id, CanchaRequest req) {
        Cancha cancha = buscar(id);
        cancha.setNombre(req.nombre());
        cancha.setDeporte(req.deporte());
        cancha.setPrecioHora(req.precioHora());
        if (req.activa() != null) {
            cancha.setActiva(req.activa());
        }
        return cancha;
    }
}
