package cl.curso.reservas.modelo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Una reserva de una cancha para un día y un rango de horas.
 * Es un record: inmutable, con getters, equals y toString automáticos.
 */
public record Reserva(int id, String cancha, String cliente,
                      LocalDate fecha, LocalTime inicio, LocalTime fin) {

    // Constructor compacto: valida los datos al crear la reserva
    public Reserva {
        if (cancha == null || cancha.isBlank()) {
            throw new IllegalArgumentException("La cancha es obligatoria");
        }
        if (cliente == null || cliente.isBlank()) {
            throw new IllegalArgumentException("El cliente es obligatorio");
        }
        if (!fin.isAfter(inicio)) {
            throw new IllegalArgumentException("La hora de fin debe ser posterior a la de inicio");
        }
    }

    /**
     * Indica si esta reserva choca con otra: misma cancha, mismo día
     * y rangos de hora que se cruzan.
     *
     * Ojo con los bordes: una reserva de 10:00 a 11:00 y otra de 11:00 a 12:00
     * NO se solapan (una termina justo cuando empieza la otra).
     *
     * @param otra la reserva con la que se compara
     * @return true si se solapan
     */
    public boolean seSolapaCon(Reserva otra) {
        // TODO 1: implementar.
        // Pista: dos rangos [a, b) y [c, d) se solapan si a < d y c < b.
        // Usa inicio.isBefore(...) y compara cancha con equals y fecha con equals.
        throw new UnsupportedOperationException("TODO 1: implementar seSolapaCon");
    }

    @Override
    public String toString() {
        return String.format("#%d %s | %s | %s %s-%s", id, cancha, cliente, fecha, inicio, fin);
    }
}
