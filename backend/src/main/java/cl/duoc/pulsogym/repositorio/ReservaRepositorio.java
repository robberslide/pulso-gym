package cl.duoc.pulsogym.repositorio;

import cl.duoc.pulsogym.modelo.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservaRepositorio extends JpaRepository<Reserva, Long> {

    // Consulta derivada del nombre del método (Spring Data la implementa sola)
    List<Reserva> findBySocioIdOrderByFechaDesc(Long socioId);

    long countByClaseIdAndFechaAndEstado(Long claseId, LocalDate fecha, String estado);

    boolean existsBySocioIdAndClaseIdAndFechaAndEstado(Long socioId, Long claseId, LocalDate fecha, String estado);
}
