package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.excepcion.ConflictoException;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.modelo.Entrenador;
import cl.duoc.pulsogym.repositorio.EntrenadorRepositorio;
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
class EntrenadorServicioTest {

    @Mock
    private EntrenadorRepositorio repositorio;

    @InjectMocks
    private EntrenadorServicio servicio;

    @Test
    @DisplayName("listar: devuelve todos los registros del repositorio")
    void listar_devuelveTodos() {
        when(repositorio.findAll()).thenReturn(List.of(nuevoEntrenador(1L), nuevoEntrenador(2L)));

        List<Entrenador> resultado = servicio.listar();

        assertEquals(2, resultado.size());
        verify(repositorio).findAll();
    }

    @Test
    @DisplayName("buscarPorId: devuelve el registro cuando existe")
    void buscarPorId_existente_loDevuelve() {
        Entrenador entrenador = nuevoEntrenador(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(entrenador));

        assertSame(entrenador, servicio.buscarPorId(1L));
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
        Entrenador entrenador = nuevoEntrenador(55L);
        when(repositorio.save(any(Entrenador.class))).thenAnswer(inv -> inv.getArgument(0));

        Entrenador resultado = servicio.crear(entrenador);

        assertNull(resultado.getId(), "El id debe quedar nulo para que la BD lo genere");
        verify(repositorio).save(entrenador);
    }

    @Test
    @DisplayName("actualizar: guarda con el id de la URL cuando el registro existe")
    void actualizar_existente_guardaConId() {
        Entrenador cambios = nuevoEntrenador(null);
        when(repositorio.findById(1L)).thenReturn(Optional.of(nuevoEntrenador(1L)));
        when(repositorio.save(any(Entrenador.class))).thenAnswer(inv -> inv.getArgument(0));

        Entrenador resultado = servicio.actualizar(1L, cambios);

        assertEquals(1L, resultado.getId().longValue());
        verify(repositorio).save(cambios);
    }

    @Test
    @DisplayName("actualizar: lanza excepción y no guarda si el registro no existe")
    void actualizar_inexistente_lanzaExcepcion() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.actualizar(99L, nuevoEntrenador(null)));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("eliminar: borra el registro cuando existe")
    void eliminar_existente_loBorra() {
        Entrenador entrenador = nuevoEntrenador(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(entrenador));

        servicio.eliminar(1L);

        verify(repositorio).delete(entrenador);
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
        Entrenador entrenador = nuevoEntrenador(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(entrenador));
        doThrow(new DataIntegrityViolationException("FK")).when(repositorio).delete(entrenador);

        ConflictoException ex = assertThrows(ConflictoException.class, () -> servicio.eliminar(1L));
        assertTrue(ex.getMessage().contains("registros asociados"));
    }

    private Entrenador nuevoEntrenador(Long id) {
        Entrenador entrenador = new Entrenador();
        entrenador.setId(id);
        return entrenador;
    }
}
