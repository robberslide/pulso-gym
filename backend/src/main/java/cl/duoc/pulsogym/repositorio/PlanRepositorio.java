package cl.duoc.pulsogym.repositorio;

import cl.duoc.pulsogym.modelo.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlanRepositorio extends JpaRepository<Plan, Long> {
}
