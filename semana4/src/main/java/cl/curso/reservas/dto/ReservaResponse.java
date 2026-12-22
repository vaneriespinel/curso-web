package cl.curso.reservas.dto;

import cl.curso.reservas.modelo.Reserva;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Lo que devuelve la API para una reserva. En JSON:
 *   {"id": 9, "canchaId": 1, "cancha": "Fútbol 1", "usuarioId": 1, "usuario": "Ana Rojas",
 *    "fecha": "2026-11-02", "horaInicio": "10:00:00", "horaFin": "11:00:00", "estado": "CONFIRMADA"}
 */
public record ReservaResponse(Integer id, Integer canchaId, String cancha, Integer usuarioId, String usuario,
                              LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String estado) {

    public static ReservaResponse desde(Reserva r) {
        return new ReservaResponse(
                r.getId(),
                r.getCancha().getId(),
                r.getCancha().getNombre(),
                r.getUsuario().getId(),
                r.getUsuario().getNombre(),
                r.getFecha(),
                r.getHoraInicio(),
                r.getHoraFin(),
                r.getEstado());
    }
}
