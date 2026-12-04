package cl.duoc.pulsogym.repositorio;

import cl.duoc.pulsogym.modelo.Membresia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MembresiaRepositorio extends JpaRepository<Membresia, Long> {

    // Consulta derivada del nombre del método (Spring Data la implementa sola)
    List<Membresia> findBySocioIdOrderByFechaInicioDesc(Long socioId);
}
