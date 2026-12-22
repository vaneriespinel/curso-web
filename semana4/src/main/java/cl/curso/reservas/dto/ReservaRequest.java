package cl.curso.reservas.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Cuerpo de POST /reservas:
 *   {"canchaId": 6, "fecha": "2026-11-25", "horaInicio": "18:00", "horaFin": "19:00"}
 *
 * Desde la semana 4 ya NO viene usuarioId: la reserva queda a nombre del usuario
 * del token (mira ReservaController.crear).
 *
 * TODO 1b: los cuatro campos son obligatorios (@NotNull con su message).
 * Que horaFin sea posterior a horaInicio compara DOS campos: eso va en el servicio (TODO 3).
 */
public record ReservaRequest(Integer canchaId, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) {
}
