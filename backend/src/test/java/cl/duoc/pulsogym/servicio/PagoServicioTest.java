package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.excepcion.ConflictoException;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.modelo.Membresia;
import cl.duoc.pulsogym.modelo.Pago;
import cl.duoc.pulsogym.repositorio.MembresiaRepositorio;
import cl.duoc.pulsogym.repositorio.PagoRepositorio;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagoServicioTest {

    @Mock
    private PagoRepositorio repositorio;

    @Mock
    private MembresiaRepositorio membresiaRepositorio;

    @InjectMocks
    private PagoServicio servicio;

    @Test
    @DisplayName("listar: devuelve todos los registros del repositorio")
    void listar_devuelveTodos() {
        when(repositorio.findAll()).thenReturn(List.of(nuevoPago(1L), nuevoPago(2L)));

        List<Pago> resultado = servicio.listar();

        assertEquals(2, resultado.size());
        verify(repositorio).findAll();
    }

    @Test
    @DisplayName("buscarPorId: devuelve el registro cuando existe")
    void buscarPorId_existente_loDevuelve() {
        Pago pago = nuevoPago(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(pago));

        assertSame(pago, servicio.buscarPorId(1L));
    }

    @Test
    @DisplayName("buscarPorId: lanza RecursoNoEncontradoException cuando no existe")
    void buscarPorId_inexistente_lanzaExcepcion() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.buscarPorId(99L));
        assertTrue(ex.getMessage().contains("99"));
    }

    @Test
    @DisplayName("crear: ignora el id enviado y guarda un registro nuevo")
    void crear_guardaConIdNulo() {
        Pago pago = nuevoPago(55L);
        Membresia membresiaCompleto = referenciaMembresia(10L);
        when(membresiaRepositorio.findById(10L)).thenReturn(Optional.of(membresiaCompleto));
        when(repositorio.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));

        Pago resultado = servicio.crear(pago);

        assertNull(resultado.getId(), "El id debe quedar nulo para que la BD lo genere");
        assertSame(membresiaCompleto, resultado.getMembresia(), "Debe usar la entidad Membresia buscada en la BD");
        verify(repositorio).save(pago);
    }

    @Test
    @DisplayName("crear: si membresia no existe lanza RecursoNoEncontradoException y no guarda")
    void crear_relacionInexistente_lanzaExcepcion() {
        Pago pago = nuevoPago(null);
        when(membresiaRepositorio.findById(10L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.crear(pago));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("actualizar: guarda con el id de la URL cuando el registro existe")
    void actualizar_existente_guardaConId() {
        Pago cambios = nuevoPago(null);
        when(repositorio.findById(1L)).thenReturn(Optional.of(nuevoPago(1L)));
        Membresia membresiaCompleto = referenciaMembresia(10L);
        when(membresiaRepositorio.findById(10L)).thenReturn(Optional.of(membresiaCompleto));
        when(repositorio.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));

        Pago resultado = servicio.actualizar(1L, cambios);

        assertEquals(1L, resultado.getId().longValue());
        assertSame(membresiaCompleto, resultado.getMembresia(), "Debe usar la entidad Membresia buscada en la BD");
        verify(repositorio).save(cambios);
    }

    @Test
    @DisplayName("actualizar: lanza excepción y no guarda si el registro no existe")
    void actualizar_inexistente_lanzaExcepcion() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.actualizar(99L, nuevoPago(null)));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("eliminar: borra el registro cuando existe")
    void eliminar_existente_loBorra() {
        Pago pago = nuevoPago(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(pago));

        servicio.eliminar(1L);

        verify(repositorio).delete(pago);
    }

    @Test
    @DisplayName("eliminar: lanza excepción si el registro no existe")
    void eliminar_inexistente_lanzaExcepcion() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.eliminar(99L));
        verify(repositorio, never()).delete(any());
    }

    @Test
    @DisplayName("eliminar: lanza ConflictoException si tiene registros asociados")
    void eliminar_conRegistrosAsociados_lanzaConflicto() {
        Pago pago = nuevoPago(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(pago));
        doThrow(new DataIntegrityViolationException("FK")).when(repositorio).delete(pago);

        ConflictoException ex = assertThrows(ConflictoException.class, () -> servicio.eliminar(1L));
        assertTrue(ex.getMessage().contains("registros asociados"));
    }

    private Pago nuevoPago(Long id) {
        Pago pago = new Pago();
        pago.setId(id);
        pago.setMembresia(referenciaMembresia(10L));
        return pago;
    }

    private Membresia referenciaMembresia(Long id) {
        Membresia membresia = new Membresia();
        membresia.setId(id);
        return membresia;
    }
}
