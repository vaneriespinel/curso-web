package cl.curso.reservas.servicio;

import cl.curso.reservas.modelo.Reserva;
import cl.curso.reservas.repositorio.ReservaRepositorio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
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
        Reserva nueva = new Reserva(repositorio.siguienteId(), cancha, cliente, fecha, inicio, fin);
        for (Reserva existente : repositorio.buscarTodas()) {
            if (nueva.seSolapaCon(existente)) {
                throw new ReservaSolapadaException(existente);
            }
        }
        repositorio.guardar(nueva);
        return nueva;
    }

    /** Todas las reservas de una cancha, en el orden en que se crearon. */
    public List<Reserva> listarPorCancha(String cancha) {
        List<Reserva> resultado = new ArrayList<>();
        for (Reserva reserva : repositorio.buscarTodas()) {
            if (reserva.cancha().equals(cancha)) {
                resultado.add(reserva);
            }
        }
        return resultado;
    }

    public List<Reserva> listarTodas() {
        return repositorio.buscarTodas();
    }

    /** Cancela una reserva. Retorna false si el id no existe. */
    public boolean cancelar(int id) {
        return repositorio.eliminar(id);
    }
}
