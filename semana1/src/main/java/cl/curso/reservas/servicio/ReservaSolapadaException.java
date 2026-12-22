package cl.curso.reservas.servicio;

import cl.curso.reservas.modelo.Reserva;

/** Se lanza cuando una reserva nueva choca con una existente. */
public class ReservaSolapadaException extends RuntimeException {

    public ReservaSolapadaException(Reserva existente) {
        super("La cancha ya está reservada en ese horario: " + existente);
    }
}
