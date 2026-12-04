package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.modelo.Clase;
import cl.duoc.pulsogym.repositorio.ClaseRepositorio;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.excepcion.ConflictoException;
import cl.duoc.pulsogym.repositorio.EntrenadorRepositorio;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ClaseServicio {

    private final ClaseRepositorio repositorio;
    private final EntrenadorRepositorio entrenadorRepositorio;

    public ClaseServicio(ClaseRepositorio repositorio, EntrenadorRepositorio entrenadorRepositorio) {
        this.repositorio = repositorio;
        this.entrenadorRepositorio = entrenadorRepositorio;
    }

    public List<Clase> listar() {
        return repositorio.findAll();
    }

    public Clase buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Clase", id));
    }

    @Transactional
    public Clase crear(Clase clase) {
        clase.setId(null);
        resolverRelaciones(clase);
        return repositorio.save(clase);
    }

    @Transactional
    public Clase actualizar(Long id, Clase clase) {
        buscarPorId(id); // lanza 404 si no existe
        clase.setId(id);
        resolverRelaciones(clase);
        return repositorio.save(clase);
    }

    public void eliminar(Long id) {
        Clase existente = buscarPorId(id);
        try {
            repositorio.delete(existente);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictoException("La clase no se puede eliminar porque tiene registros asociados");
        }
    }

    // Busca en la BD las entidades relacionadas a partir del id que envía el frontend
    private void resolverRelaciones(Clase clase) {
        Long entrenadorId = clase.getEntrenador().getId();
        clase.setEntrenador(entrenadorRepositorio.findById(entrenadorId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Entrenador", entrenadorId)));
    }
}
