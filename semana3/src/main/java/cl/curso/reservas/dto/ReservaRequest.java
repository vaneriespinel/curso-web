package cl.curso.reservas.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Cuerpo de POST /reservas:
 *   {"canchaId": 6, "usuarioId": 7, "fecha": "2026-11-25", "horaInicio": "18:00", "horaFin": "19:00"}
 * Jackson convierte los textos de fecha y hora a LocalDate y LocalTime solo.
 */
public record ReservaRequest(Integer canchaId, Integer usuarioId, LocalDate fecha,
                             LocalTime horaInicio, LocalTime horaFin) {
}
