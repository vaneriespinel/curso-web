package cl.curso.reservas.repositorio;

// TODO 2b: interfaz ReservaRepository que extienda JpaRepository<Reserva, Integer>.
// Para los filtros de GET /reservas necesitarás consultas derivadas, por ejemplo:
//   List<Reserva> findByCanchaIdAndFechaOrderByHoraInicio(Integer canchaId, LocalDate fecha);
// Mira LibroRepository.java en biblioteca-api para más ejemplos.
import cl.curso.reservas.modelo.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Integer> {

    List<Reserva> findByCanchaIdAndFechaOrderByHoraInicio(
        Integer canchaId, LocalDate fecha);

}