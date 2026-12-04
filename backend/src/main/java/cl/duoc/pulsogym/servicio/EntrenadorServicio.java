package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.modelo.Entrenador;
import cl.duoc.pulsogym.repositorio.EntrenadorRepositorio;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.excepcion.ConflictoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class EntrenadorServicio {

    private final EntrenadorRepositorio repositorio;

    public EntrenadorServicio(EntrenadorRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public List<Entrenador> listar() {
        return repositorio.findAll();
    }

    public Entrenador buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Entrenador", id));
    }

    @Transactional
    public Entrenador crear(Entrenador entrenador) {
        entrenador.setId(null);
        return repositorio.save(entrenador);
    }

    @Transactional
    public Entrenador actualizar(Long id, Entrenador entrenador) {
        buscarPorId(id); // lanza 404 si no existe
        entrenador.setId(id);
        return repositorio.save(entrenador);
    }

    public void eliminar(Long id) {
        Entrenador existente = buscarPorId(id);
        try {
            repositorio.delete(existente);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictoException("El entrenador no se puede eliminar porque tiene registros asociados");
        }
    }
}
