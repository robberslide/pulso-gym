package cl.duoc.pulsogym.repositorio;

import cl.duoc.pulsogym.modelo.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PagoRepositorio extends JpaRepository<Pago, Long> {

    // Consulta derivada del nombre del método (Spring Data la implementa sola)
    List<Pago> findByMembresiaSocioIdOrderByFechaPagoDesc(Long socioId);
}
