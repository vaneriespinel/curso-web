package cl.curso.reservas.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Lo que devuelve la API para una reserva. En JSON:
 *   {"id": 9, "canchaId": 1, "cancha": "Fútbol 1", "usuarioId": 1, "usuario": "Ana Rojas",
 *    "fecha": "2026-11-02", "horaInicio": "10:00:00", "horaFin": "11:00:00", "estado": "CONFIRMADA"}
 */
public record ReservaResponse(Integer id, Integer canchaId, String cancha, Integer usuarioId, String usuario,
                              LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String estado) {

    // TODO 2e: cuando exista la clase Reserva, agrega aquí:
    //   public static ReservaResponse desde(Reserva r) { ... }
    // que arme la respuesta a partir de la entidad. Modelo: LibroResponse.desde en biblioteca-api.
}
