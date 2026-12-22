package cl.curso.reservas.repositorio;

import cl.curso.reservas.modelo.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Integer> {

    List<Reserva> findByCanchaIdAndFechaOrderByHoraInicio(Integer canchaId, LocalDate fecha);

    List<Reserva> findByCanchaIdOrderByFechaAscHoraInicioAsc(Integer canchaId);

    List<Reserva> findByFechaOrderByHoraInicio(LocalDate fecha);

    List<Reserva> findByUsuarioIdOrderByFechaAscHoraInicioAsc(Integer usuarioId);

    /**
     * Cuenta las reservas CONFIRMADAS de una cancha, en una fecha, que se cruzan con
     * el horario pedido. Es la misma regla de seSolapaCon (semana 1) y de la consulta
     * C8 (semana 2): dos rangos se cruzan si cada uno empieza antes de que termine el otro.
     * Con "<" (y no "<=") una reserva que empieza justo cuando termina otra NO es solape.
     */
    @Query("""
            select count(r) from Reserva r
            where r.cancha.id = :canchaId
              and r.fecha = :fecha
              and r.estado = 'CONFIRMADA'
              and r.horaInicio < :horaFin
              and :horaInicio < r.horaFin
            """)
    long contarSolapes(@Param("canchaId") Integer canchaId, @Param("fecha") LocalDate fecha,
                       @Param("horaInicio") LocalTime horaInicio, @Param("horaFin") LocalTime horaFin);
}
