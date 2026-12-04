package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.modelo.Pago;
import cl.duoc.pulsogym.repositorio.PagoRepositorio;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.excepcion.ConflictoException;
import cl.duoc.pulsogym.repositorio.MembresiaRepositorio;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PagoServicio {

    private final PagoRepositorio repositorio;
    private final MembresiaRepositorio membresiaRepositorio;

    public PagoServicio(PagoRepositorio repositorio, MembresiaRepositorio membresiaRepositorio) {
        this.repositorio = repositorio;
        this.membresiaRepositorio = membresiaRepositorio;
    }

    public List<Pago> listar() {
        return repositorio.findAll();
    }

    public Pago buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pago", id));
    }

    @Transactional
    public Pago crear(Pago pago) {
        pago.setId(null);
        resolverRelaciones(pago);
        return repositorio.save(pago);
    }

    @Transactional
    public Pago actualizar(Long id, Pago pago) {
        buscarPorId(id); // lanza 404 si no existe
        pago.setId(id);
        resolverRelaciones(pago);
        return repositorio.save(pago);
    }

    public void eliminar(Long id) {
        Pago existente = buscarPorId(id);
        try {
            repositorio.delete(existente);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictoException("El pago no se puede eliminar porque tiene registros asociados");
        }
    }

    // Busca en la BD las entidades relacionadas a partir del id que envía el frontend
    private void resolverRelaciones(Pago pago) {
        Long membresiaId = pago.getMembresia().getId();
        pago.setMembresia(membresiaRepositorio.findById(membresiaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Membresia", membresiaId)));
    }
}
