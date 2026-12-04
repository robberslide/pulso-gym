package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.modelo.Plan;
import cl.duoc.pulsogym.repositorio.PlanRepositorio;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.excepcion.ConflictoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PlanServicio {

    private final PlanRepositorio repositorio;

    public PlanServicio(PlanRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public List<Plan> listar() {
        return repositorio.findAll();
    }

    public Plan buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Plan", id));
    }

    @Transactional
    public Plan crear(Plan plan) {
        plan.setId(null);
        return repositorio.save(plan);
    }

    @Transactional
    public Plan actualizar(Long id, Plan plan) {
        buscarPorId(id); // lanza 404 si no existe
        plan.setId(id);
        return repositorio.save(plan);
    }

    public void eliminar(Long id) {
        Plan existente = buscarPorId(id);
        try {
            repositorio.delete(existente);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictoException("El plan no se puede eliminar porque tiene registros asociados");
        }
    }
}
