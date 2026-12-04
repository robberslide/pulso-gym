package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.dto.PedidoActualizacion;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.modelo.Pedido;
import cl.duoc.pulsogym.repositorio.PedidoRepositorio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServicioTest {

    @Mock
    private PedidoRepositorio repositorio;

    @InjectMocks
    private PedidoServicio servicio;

    private Pedido pedido(Long id) {
        Pedido p = new Pedido();
        p.setId(id);
        p.setEstado("PAGADO");
        p.setMetodoPago("DEBITO");
        p.setTotal(29990);
        return p;
    }

    @Test
    @DisplayName("listar: devuelve todos los pedidos")
    void listar_devuelveTodos() {
        when(repositorio.findAll()).thenReturn(List.of(pedido(1L), pedido(2L)));

        assertEquals(2, servicio.listar().size());
    }

    @Test
    @DisplayName("buscarPorId: lanza excepción si no existe")
    void buscarPorId_inexistente_lanzaExcepcion() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.buscarPorId(99L));
    }

    @Test
    @DisplayName("actualizar: cambia estado y método de pago, sin tocar el total")
    void actualizar_cambiaEstadoYMetodo() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(pedido(1L)));
        when(repositorio.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        Pedido r = servicio.actualizar(1L, new PedidoActualizacion("ANULADO", "TRANSFERENCIA"));

        assertEquals("ANULADO", r.getEstado());
        assertEquals("TRANSFERENCIA", r.getMetodoPago());
        assertEquals(29990, r.getTotal().intValue());
    }

    @Test
    @DisplayName("actualizar: no guarda si el pedido no existe")
    void actualizar_inexistente_lanzaExcepcion() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.actualizar(99L, new PedidoActualizacion("ANULADO", "DEBITO")));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("eliminar: borra el pedido existente")
    void eliminar_existente_loBorra() {
        Pedido p = pedido(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(p));

        servicio.eliminar(1L);

        verify(repositorio).delete(p);
    }
}
