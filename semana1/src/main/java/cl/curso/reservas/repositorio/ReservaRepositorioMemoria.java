package cl.curso.reservas.repositorio;

import cl.curso.reservas.modelo.Reserva;

import java.util.ArrayList;
import java.util.List;

/**
 * Guarda las reservas en una lista en memoria.
 * Se pierden al cerrar el programa (ver desafío extra en el README).
 */
public class ReservaRepositorioMemoria implements ReservaRepositorio {

    private final List<Reserva> reservas = new ArrayList<>();
    private int ultimoId = 0;

    @Override
    public void guardar(Reserva reserva) {
        reservas.add(reserva);
    }

    @Override
    public List<Reserva> buscarTodas() {
        return List.copyOf(reservas);
    }

    @Override
    public boolean eliminar(int id) {
        return reservas.removeIf(r -> r.id() == id);
    }

    @Override
    public int siguienteId() {
        ultimoId++;
        return ultimoId;
    }
}
