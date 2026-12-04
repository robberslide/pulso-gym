package cl.duoc.pulsogym.repositorio;

import cl.duoc.pulsogym.modelo.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepositorio extends JpaRepository<Pedido, Long> {

    List<Pedido> findBySocioIdOrderByIdDesc(Long socioId);
}
