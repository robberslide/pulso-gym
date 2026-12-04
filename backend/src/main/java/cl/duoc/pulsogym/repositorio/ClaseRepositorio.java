package cl.duoc.pulsogym.repositorio;

import cl.duoc.pulsogym.modelo.Clase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClaseRepositorio extends JpaRepository<Clase, Long> {
}
