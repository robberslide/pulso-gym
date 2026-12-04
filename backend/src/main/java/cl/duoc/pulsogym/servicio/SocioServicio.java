package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.modelo.Socio;
import cl.duoc.pulsogym.repositorio.SocioRepositorio;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.excepcion.ConflictoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class SocioServicio {

    private final SocioRepositorio repositorio;

    public SocioServicio(SocioRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public List<Socio> listar() {
        return repositorio.findAll();
    }

    public Socio buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Socio", id));
    }

    @Transactional
    public Socio crear(Socio socio) {
        socio.setId(null);
        return repositorio.save(socio);
    }

    @Transactional
    public Socio actualizar(Long id, Socio socio) {
        buscarPorId(id); // lanza 404 si no existe
        socio.setId(id);
        return repositorio.save(socio);
    }

    public void eliminar(Long id) {
        Socio existente = buscarPorId(id);
        try {
            repositorio.delete(existente);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictoException("El socio no se puede eliminar porque tiene registros asociados");
        }
    }
}
