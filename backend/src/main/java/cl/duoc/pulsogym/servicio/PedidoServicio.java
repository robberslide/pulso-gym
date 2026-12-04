package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.dto.PedidoActualizacion;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.modelo.Pedido;
import cl.duoc.pulsogym.repositorio.PedidoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Gestión de pedidos desde el panel (los pedidos se crean cuando el cliente paga su carrito)
@Service
public class PedidoServicio {

    private final PedidoRepositorio repositorio;

    public PedidoServicio(PedidoRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public List<Pedido> listar() {
        return repositorio.findAll();
    }

    public Pedido buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido", id));
    }

    @Transactional
    public Pedido actualizar(Long id, PedidoActualizacion datos) {
        Pedido pedido = buscarPorId(id);
        pedido.setEstado(datos.estado());
        pedido.setMetodoPago(datos.metodoPago());
        return repositorio.save(pedido);
    }

    public void eliminar(Long id) {
        repositorio.delete(buscarPorId(id));
    }
}
