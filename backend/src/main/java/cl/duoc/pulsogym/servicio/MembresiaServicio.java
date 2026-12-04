package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.modelo.Membresia;
import cl.duoc.pulsogym.repositorio.MembresiaRepositorio;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.excepcion.ConflictoException;
import cl.duoc.pulsogym.repositorio.SocioRepositorio;
import cl.duoc.pulsogym.repositorio.PlanRepositorio;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class MembresiaServicio {

    private final MembresiaRepositorio repositorio;
    private final SocioRepositorio socioRepositorio;
    private final PlanRepositorio planRepositorio;

    public MembresiaServicio(MembresiaRepositorio repositorio, SocioRepositorio socioRepositorio, PlanRepositorio planRepositorio) {
        this.repositorio = repositorio;
        this.socioRepositorio = socioRepositorio;
        this.planRepositorio = planRepositorio;
    }

    public List<Membresia> listar() {
        return repositorio.findAll();
    }

    public Membresia buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Membresia", id));
    }

    @Transactional
    public Membresia crear(Membresia membresia) {
        membresia.setId(null);
        resolverRelaciones(membresia);
        return repositorio.save(membresia);
    }

    @Transactional
    public Membresia actualizar(Long id, Membresia membresia) {
        buscarPorId(id); // lanza 404 si no existe
        membresia.setId(id);
        resolverRelaciones(membresia);
        return repositorio.save(membresia);
    }

    public void eliminar(Long id) {
        Membresia existente = buscarPorId(id);
        try {
            repositorio.delete(existente);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictoException("La membresía no se puede eliminar porque tiene registros asociados");
        }
    }

    // Busca en la BD las entidades relacionadas a partir del id que envía el frontend
    private void resolverRelaciones(Membresia membresia) {
        Long socioId = membresia.getSocio().getId();
        membresia.setSocio(socioRepositorio.findById(socioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Socio", socioId)));
        Long planId = membresia.getPlan().getId();
        membresia.setPlan(planRepositorio.findById(planId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Plan", planId)));
    }
}
