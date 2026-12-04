package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.modelo.Reserva;
import cl.duoc.pulsogym.repositorio.ReservaRepositorio;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.excepcion.ConflictoException;
import cl.duoc.pulsogym.repositorio.SocioRepositorio;
import cl.duoc.pulsogym.repositorio.ClaseRepositorio;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ReservaServicio {

    private final ReservaRepositorio repositorio;
    private final SocioRepositorio socioRepositorio;
    private final ClaseRepositorio claseRepositorio;

    public ReservaServicio(ReservaRepositorio repositorio, SocioRepositorio socioRepositorio, ClaseRepositorio claseRepositorio) {
        this.repositorio = repositorio;
        this.socioRepositorio = socioRepositorio;
        this.claseRepositorio = claseRepositorio;
    }

    public List<Reserva> listar() {
        return repositorio.findAll();
    }

    public Reserva buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva", id));
    }

    @Transactional
    public Reserva crear(Reserva reserva) {
        reserva.setId(null);
        resolverRelaciones(reserva);
        return repositorio.save(reserva);
    }

    @Transactional
    public Reserva actualizar(Long id, Reserva reserva) {
        buscarPorId(id); // lanza 404 si no existe
        reserva.setId(id);
        resolverRelaciones(reserva);
        return repositorio.save(reserva);
    }

    public void eliminar(Long id) {
        Reserva existente = buscarPorId(id);
        try {
            repositorio.delete(existente);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictoException("La reserva no se puede eliminar porque tiene registros asociados");
        }
    }

    // Busca en la BD las entidades relacionadas a partir del id que envía el frontend
    private void resolverRelaciones(Reserva reserva) {
        Long socioId = reserva.getSocio().getId();
        reserva.setSocio(socioRepositorio.findById(socioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Socio", socioId)));
        Long claseId = reserva.getClase().getId();
        reserva.setClase(claseRepositorio.findById(claseId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Clase", claseId)));
    }
}
