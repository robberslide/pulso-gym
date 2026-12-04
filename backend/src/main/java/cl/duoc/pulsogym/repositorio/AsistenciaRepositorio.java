package cl.duoc.pulsogym.repositorio;

import cl.duoc.pulsogym.modelo.Asistencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AsistenciaRepositorio extends JpaRepository<Asistencia, Long> {

    // Consulta derivada del nombre del método (Spring Data la implementa sola)
    List<Asistencia> findBySocioIdOrderByFechaDesc(Long socioId);
}
