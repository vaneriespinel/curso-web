package cl.curso.reservas.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Cuerpo de POST /reservas:
 *   {"canchaId": 6, "fecha": "2026-11-25", "horaInicio": "18:00", "horaFin": "19:00"}
 *
 * Desde la semana 4 ya NO viene usuarioId: la reserva queda a nombre del usuario
 * del token (mira ReservaController.crear).
 *
 * Los cuatro campos son obligatorios (@NotNull con su message).
 * Que horaFin sea posterior a horaInicio compara DOS campos: eso va en el servicio (ReservaService.crear).
 */
public record ReservaRequest(

        @NotNull(message = "La cancha es obligatoria")
        Integer canchaId,

        @NotNull(message = "La fecha es obligatoria")
        LocalDate fecha,

        @NotNull(message = "La hora de inicio es obligatoria")
        LocalTime horaInicio,

        @NotNull(message = "La hora de fin es obligatoria")
        LocalTime horaFin) {
}
