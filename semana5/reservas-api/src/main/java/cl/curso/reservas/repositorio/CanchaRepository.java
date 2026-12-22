package cl.curso.reservas.repositorio;

import cl.curso.reservas.modelo.Cancha;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CanchaRepository extends JpaRepository<Cancha, Integer> {
}
