package cl.curso.reservas.servicio;

// TODO 2c: clase ReservaService (@Service) que recibe en su constructor
// ReservaRepository, CanchaRepository y UsuarioRepository, con:
//   List<ReservaResponse> listar(Integer canchaId, LocalDate fecha)
//       los dos filtros son opcionales (pueden ser null); orden: fecha y hora de inicio
//   Optional<ReservaResponse> buscar(Integer id)
//   ReservaResponse crear(ReservaRequest req)
//       si la cancha o el usuario no existen: 400 Bad Request
//       (throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No existe la cancha ..."))
//   Optional<ReservaResponse> cancelar(Integer id)
// Marca los métodos con @Transactional (los de lectura con readOnly = true):
// es necesario para poder leer reserva.getCancha().getNombre() al armar la respuesta.

import cl.curso.reservas.dto.ReservaRequest;
import cl.curso.reservas.dto.ReservaResponse;
import cl.curso.reservas.modelo.Reserva;
import cl.curso.reservas.modelo.Cancha;
import cl.curso.reservas.modelo.Usuario;
import cl.curso.reservas.repositorio.ReservaRepository;
import cl.curso.reservas.repositorio.CanchaRepository;
import cl.curso.reservas.repositorio.UsuarioRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ReservaService {
    private final ReservaRepository reservas;
    private final CanchaRepository canchas;
    private final UsuarioRepository usuarios;
    public ReservaService(
        ReservaRepository reservas,
        CanchaRepository canchas,
        UsuarioRepository usuarios) {

        this.reservas = reservas;
        this.canchas = canchas;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public List<ReservaResponse> listar(
        Integer canchaId, LocalDate fecha) {

        return reservas.findAll(Sort.by("fecha", "horaInicio"))
            .stream()
            .filter(r -> canchaId == null ||
                r.getCancha().getId().equals(canchaId))
            .filter(r -> fecha == null ||
                r.getFecha().equals(fecha))
            .map(ReservaResponse::desde)
            .toList();
    }

    @Transactional(readOnly = true)
    public Optional<ReservaResponse> buscar(Integer id) {

        return reservas.findById(id)
            .map(ReservaResponse::desde);
    }

    @Transactional
    public ReservaResponse crear(ReservaRequest req) {

        if (req.canchaId() == null ||
            req.usuarioId() == null ||
            req.fecha() == null ||
            req.horaInicio() == null ||
            req.horaFin() == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Todos los datos son obligatorios"
            );
        }

        Cancha cancha = canchas.findById(req.canchaId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No existe la cancha " + req.canchaId()
            ));

        Usuario usuario = usuarios.findById(req.usuarioId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No existe el usuario " + req.usuarioId()
            ));

        Reserva nueva = new Reserva(
            cancha,
            usuario,
            req.fecha(),
            req.horaInicio(),
            req.horaFin()
        );

        Reserva creada = reservas.save(nueva);

        return ReservaResponse.desde(creada);
    }

    @Transactional
    public Optional<ReservaResponse> cancelar(Integer id) {

        return reservas.findById(id).map(reserva -> {

            reserva.cancelar();

            Reserva cancelada = reservas.save(reserva);

            return ReservaResponse.desde(cancelada);
        });
    }
}