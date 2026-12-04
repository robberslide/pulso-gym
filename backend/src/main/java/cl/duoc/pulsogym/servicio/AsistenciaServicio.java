package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.modelo.Asistencia;
import cl.duoc.pulsogym.repositorio.AsistenciaRepositorio;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.excepcion.ConflictoException;
import cl.duoc.pulsogym.repositorio.SocioRepositorio;
import cl.duoc.pulsogym.repositorio.ClaseRepositorio;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AsistenciaServicio {

    private final AsistenciaRepositorio repositorio;
    private final SocioRepositorio socioRepositorio;
    private final ClaseRepositorio claseRepositorio;

    public AsistenciaServicio(AsistenciaRepositorio repositorio, SocioRepositorio socioRepositorio, ClaseRepositorio claseRepositorio) {
        this.repositorio = repositorio;
        this.socioRepositorio = socioRepositorio;
        this.claseRepositorio = claseRepositorio;
    }

    public List<Asistencia> listar() {
        return repositorio.findAll();
    }

    public Asistencia buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Asistencia", id));
    }

    @Transactional
    public Asistencia crear(Asistencia asistencia) {
        asistencia.setId(null);
        resolverRelaciones(asistencia);
        return repositorio.save(asistencia);
    }

    @Transactional
    public Asistencia actualizar(Long id, Asistencia asistencia) {
        buscarPorId(id); // lanza 404 si no existe
        asistencia.setId(id);
        resolverRelaciones(asistencia);
        return repositorio.save(asistencia);
    }

    public void eliminar(Long id) {
        Asistencia existente = buscarPorId(id);
        try {
            repositorio.delete(existente);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictoException("La asistencia no se puede eliminar porque tiene registros asociados");
        }
    }

    // Busca en la BD las entidades relacionadas a partir del id que envía el frontend
    private void resolverRelaciones(Asistencia asistencia) {
        Long socioId = asistencia.getSocio().getId();
        asistencia.setSocio(socioRepositorio.findById(socioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Socio", socioId)));
        Long claseId = asistencia.getClase().getId();
        asistencia.setClase(claseRepositorio.findById(claseId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Clase", claseId)));
    }
}
