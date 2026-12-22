package cl.curso.reservas.servicio;

import cl.curso.reservas.modelo.Reserva;
import cl.curso.reservas.repositorio.ReservaRepositorioMemoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservaServicioTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 10);
    private ReservaServicio servicio;

    @BeforeEach
    void setUp() {
        // Cada test parte con un repositorio vacío
        servicio = new ReservaServicio(new ReservaRepositorioMemoria());
    }

    private Reserva crear(String cancha, String inicio, String fin) {
        return servicio.crear(cancha, "Ana", HOY, LocalTime.parse(inicio), LocalTime.parse(fin));
    }

    @Test
    void creaReservaYAsignaIdsCorrelativos() {
        Reserva r1 = crear("Fútbol 1", "10:00", "11:00");
        Reserva r2 = crear("Fútbol 1", "11:00", "12:00");
        assertEquals(1, r1.id());
        assertEquals(2, r2.id());
        assertEquals(2, servicio.listarTodas().size());
    }

    @Test
    void rechazaReservaSolapadaYNoLaGuarda() {
        crear("Fútbol 1", "10:00", "11:00");
        assertThrows(ReservaSolapadaException.class, () -> crear("Fútbol 1", "10:30", "11:30"));
        assertEquals(1, servicio.listarTodas().size());
    }

    @Test
    void listaSoloLasReservasDeUnaCancha() {
        crear("Fútbol 1", "10:00", "11:00");
        crear("Tenis 1", "10:00", "11:00");
        crear("Fútbol 1", "12:00", "13:00");
        assertEquals(2, servicio.listarPorCancha("Fútbol 1").size());
        assertEquals(1, servicio.listarPorCancha("Tenis 1").size());
    }

    @Test
    void cancelarLiberaElHorario() {
        Reserva r = crear("Fútbol 1", "10:00", "11:00");
        assertTrue(servicio.cancelar(r.id()));
        // Ahora el mismo horario debe poder reservarse de nuevo
        crear("Fútbol 1", "10:00", "11:00");
        assertEquals(1, servicio.listarTodas().size());
    }

    @Test
    void cancelarIdInexistenteRetornaFalse() {
        assertFalse(servicio.cancelar(99));
    }

    // Test propio 1: una reserva que empieza y termina a la misma hora no es válida
    @Test
    void rechazaReservaQueEmpiezaYTerminaALaMismaHora() {
        assertThrows(IllegalArgumentException.class, () -> crear("Fútbol 1", "10:00", "10:00"));
        assertEquals(0, servicio.listarTodas().size());
    }

    // Test propio 2: la misma hora en canchas distintas NO es un solape
    @Test
    void permiteMismaHoraEnCanchasDistintas() {
        crear("Fútbol 1", "10:00", "11:00");
        crear("Tenis 1", "10:00", "11:00");
        assertEquals(2, servicio.listarTodas().size());
    }
}
