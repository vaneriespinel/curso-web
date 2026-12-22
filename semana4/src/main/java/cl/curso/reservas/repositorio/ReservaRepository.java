package cl.curso.reservas.repositorio;

import cl.curso.reservas.modelo.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Integer> {

    List<Reserva> findByCanchaIdAndFechaOrderByHoraInicio(Integer canchaId, LocalDate fecha);

    List<Reserva> findByCanchaIdOrderByFechaAscHoraInicioAsc(Integer canchaId);

    List<Reserva> findByFechaOrderByHoraInicio(LocalDate fecha);

    List<Reserva> findByUsuarioIdOrderByFechaAscHoraInicioAsc(Integer usuarioId);

    // TODO 3a: un método que cuente las reservas CONFIRMADAS de una cancha, en una fecha,
    // que se crucen con un horario. Escríbelo con @Query en JPQL:
    //
    //   @Query("""
    //           select count(r) from Reserva r
    //           where ...
    //           """)
    //   long contarSolapes(@Param("canchaId") Integer canchaId, @Param("fecha") LocalDate fecha,
    //                      @Param("horaInicio") LocalTime horaInicio, @Param("horaFin") LocalTime horaFin);
    //
    // JPQL se parece a SQL, pero usa clases y atributos: Reserva r, r.cancha.id, r.horaInicio.
    // La condición de solape es la de seSolapaCon (semana 1) y de la consulta C8 (semana 2).
    // Necesitarás los imports org.springframework.data.jpa.repository.Query,
    // org.springframework.data.repository.query.Param y java.time.LocalTime.
}
