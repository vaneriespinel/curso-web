package cl.curso.reservas.repositorio;

import cl.curso.reservas.modelo.Reserva;

import java.util.List;

/**
 * Contrato para guardar y leer reservas.
 * El servicio solo conoce esta interfaz, no la implementación concreta.
 */
public interface ReservaRepositorio {

    void guardar(Reserva reserva);

    List<Reserva> buscarTodas();

    /** Elimina la reserva con ese id. Retorna true si existía. */
    boolean eliminar(int id);

    /** Entrega el siguiente id disponible (1, 2, 3, ...). */
    int siguienteId();
}
