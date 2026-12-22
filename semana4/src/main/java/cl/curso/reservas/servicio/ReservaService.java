package cl.curso.reservas.servicio;

import cl.curso.reservas.dto.ReservaRequest;
import cl.curso.reservas.dto.ReservaResponse;
import cl.curso.reservas.error.RecursoNoEncontradoException;
import cl.curso.reservas.error.ReglaNegocioException;
import cl.curso.reservas.modelo.Cancha;
import cl.curso.reservas.modelo.Reserva;
import cl.curso.reservas.modelo.Usuario;
import cl.curso.reservas.repositorio.CanchaRepository;
import cl.curso.reservas.repositorio.ReservaRepository;
import cl.curso.reservas.repositorio.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservaService {

    private final ReservaRepository reservas;
    private final CanchaRepository canchas;
    private final UsuarioRepository usuarios;

    public ReservaService(ReservaRepository reservas, CanchaRepository canchas, UsuarioRepository usuarios) {
        this.reservas = reservas;
        this.canchas = canchas;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public List<ReservaResponse> listar(Integer canchaId, LocalDate fecha) {
        List<Reserva> resultado;
        if (canchaId != null && fecha != null) {
            resultado = reservas.findByCanchaIdAndFechaOrderByHoraInicio(canchaId, fecha);
        } else if (canchaId != null) {
            resultado = reservas.findByCanchaIdOrderByFechaAscHoraInicioAsc(canchaId);
        } else if (fecha != null) {
            resultado = reservas.findByFechaOrderByHoraInicio(fecha);
        } else {
            resultado = reservas.findAll(Sort.by("fecha", "horaInicio"));
        }
        return resultado.stream().map(ReservaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<ReservaResponse> listarPorUsuario(Integer usuarioId) {
        if (!usuarios.existsById(usuarioId)) {
            throw new RecursoNoEncontradoException("No existe el usuario " + usuarioId);
        }
        return reservas.findByUsuarioIdOrderByFechaAscHoraInicioAsc(usuarioId)
                .stream().map(ReservaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public ReservaResponse buscar(Integer id) {
        return ReservaResponse.desde(obtener(id));
    }

    /**
     * Crea una reserva a nombre de usuarioId (el usuario del token).
     *
     * @Transactional: la revisión de solapes y el INSERT ocurren en la misma
     * transacción. Si algo falla a la mitad, no queda nada guardado (semana 2).
     */
    @Transactional
    public ReservaResponse crear(Integer usuarioId, ReservaRequest req) {
        // TODO 3b: si horaFin no es posterior a horaInicio, lanza ReglaNegocioException
        // (ManejadorErrores la convierte en 400). Pista: LocalTime tiene isAfter().
        Cancha cancha = canchas.findById(req.canchaId())
                .orElseThrow(() -> new ReglaNegocioException("No existe la cancha " + req.canchaId()));
        if (!cancha.isActiva()) {
            throw new ReglaNegocioException("La cancha " + cancha.getNombre() + " no está disponible");
        }
        Usuario usuario = usuarios.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario " + usuarioId));

        // TODO 3c: usa reservas.contarSolapes(...) del TODO 3a. Si hay al menos una,
        // lanza ConflictoException con un mensaje que diga qué cancha está ocupada (-> 409).

        Reserva nueva = new Reserva(cancha, usuario, req.fecha(), req.horaInicio(), req.horaFin());
        return ReservaResponse.desde(reservas.save(nueva));
    }

    @Transactional
    public ReservaResponse cancelar(Integer id) {
        Reserva reserva = obtener(id);
        reserva.cancelar();
        return ReservaResponse.desde(reserva);
    }

    private Reserva obtener(Integer id) {
        return reservas.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la reserva " + id));
    }
}
