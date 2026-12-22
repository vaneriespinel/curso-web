package cl.curso.reservas.repositorio;

// TODO 1b: interfaz CanchaRepository que extienda JpaRepository<Cancha, Integer>.
// Modelo: UsuarioRepository.java

import cl.curso.reservas.modelo.Cancha;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CanchaRepository extends JpaRepository<Cancha, Integer> {

}
