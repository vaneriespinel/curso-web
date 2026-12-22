package cl.curso.reservas.modelo;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservaTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 10);

    private Reserva reserva(String cancha, LocalDate fecha, String inicio, String fin) {
        return new Reserva(1, cancha, "Ana", fecha, LocalTime.parse(inicio), LocalTime.parse(fin));
    }

    @Test
    void seSolapanCuandoLosHorariosSeCruzan() {
        Reserva a = reserva("Fútbol 1", HOY, "10:00", "11:00");
        Reserva b = reserva("Fútbol 1", HOY, "10:30", "11:30");
        assertTrue(a.seSolapaCon(b));
        assertTrue(b.seSolapaCon(a));
    }

    @Test
    void seSolapanCuandoUnaContieneALaOtra() {
        Reserva larga = reserva("Fútbol 1", HOY, "09:00", "12:00");
        Reserva corta = reserva("Fútbol 1", HOY, "10:00", "11:00");
        assertTrue(larga.seSolapaCon(corta));
    }

    @Test
    void noSeSolapanSiUnaTerminaJustoCuandoEmpiezaLaOtra() {
        Reserva a = reserva("Fútbol 1", HOY, "10:00", "11:00");
        Reserva b = reserva("Fútbol 1", HOY, "11:00", "12:00");
        assertFalse(a.seSolapaCon(b));
    }

    @Test
    void noSeSolapanEnDistintaCancha() {
        Reserva a = reserva("Fútbol 1", HOY, "10:00", "11:00");
        Reserva b = reserva("Tenis 1", HOY, "10:00", "11:00");
        assertFalse(a.seSolapaCon(b));
    }

    @Test
    void noSeSolapanEnDistintoDia() {
        Reserva a = reserva("Fútbol 1", HOY, "10:00", "11:00");
        Reserva b = reserva("Fútbol 1", HOY.plusDays(1), "10:00", "11:00");
        assertFalse(a.seSolapaCon(b));
    }

    @Test
    void rechazaHoraFinAnteriorAInicio() {
        assertThrows(IllegalArgumentException.class,
                () -> reserva("Fútbol 1", HOY, "12:00", "11:00"));
    }
}
