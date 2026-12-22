package cl.curso.reservas.servicio;

import cl.curso.reservas.modelo.Reserva;
import cl.curso.reservas.repositorio.ReservaRepositorio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Reglas de negocio de las reservas.
 * Recibe el repositorio por el constructor (inyección de dependencias).
 */
public class ReservaServicio {

    private final ReservaRepositorio repositorio;

    public ReservaServicio(ReservaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * Crea una reserva si no choca con ninguna existente.
     *
     * @return la reserva creada, con su id asignado
     * @throws ReservaSolapadaException si choca con otra reserva
     */
    public Reserva crear(String cancha, String cliente, LocalDate fecha,
                         LocalTime inicio, LocalTime fin) {
        // TODO 2: implementar.
        //  1. Crear la Reserva con repositorio.siguienteId().
        //  2. Recorrer repositorio.buscarTodas(); si alguna se solapa con la nueva,
        //     lanzar new ReservaSolapadaException(existente).
        //  3. Si no hay choque, guardarla y retornarla.
        throw new UnsupportedOperationException("TODO 2: implementar crear");
    }

    /** Todas las reservas de una cancha, en el orden en que se crearon. */
    public List<Reserva> listarPorCancha(String cancha) {
        // TODO 3: implementar. Filtra repositorio.buscarTodas() por nombre de cancha.
        throw new UnsupportedOperationException("TODO 3: implementar listarPorCancha");
    }

    public List<Reserva> listarTodas() {
        return repositorio.buscarTodas();
    }

    /** Cancela una reserva. Retorna false si el id no existe. */
    public boolean cancelar(int id) {
        return repositorio.eliminar(id);
    }
}
