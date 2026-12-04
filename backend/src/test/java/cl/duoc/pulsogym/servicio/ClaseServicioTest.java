package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.excepcion.ConflictoException;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.modelo.Clase;
import cl.duoc.pulsogym.modelo.Entrenador;
import cl.duoc.pulsogym.repositorio.ClaseRepositorio;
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
class ClaseServicioTest {

    @Mock
    private ClaseRepositorio repositorio;

    @Mock
    private EntrenadorRepositorio entrenadorRepositorio;

    @InjectMocks
    private ClaseServicio servicio;

    @Test
    @DisplayName("listar: devuelve todos los registros del repositorio")
    void listar_devuelveTodos() {
        when(repositorio.findAll()).thenReturn(List.of(nuevoClase(1L), nuevoClase(2L)));

        List<Clase> resultado = servicio.listar();

        assertEquals(2, resultado.size());
        verify(repositorio).findAll();
    }

    @Test
    @DisplayName("buscarPorId: devuelve el registro cuando existe")
    void buscarPorId_existente_loDevuelve() {
        Clase clase = nuevoClase(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(clase));

        assertSame(clase, servicio.buscarPorId(1L));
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
        Clase clase = nuevoClase(55L);
        Entrenador entrenadorCompleto = referenciaEntrenador(10L);
        when(entrenadorRepositorio.findById(10L)).thenReturn(Optional.of(entrenadorCompleto));
        when(repositorio.save(any(Clase.class))).thenAnswer(inv -> inv.getArgument(0));

        Clase resultado = servicio.crear(clase);

        assertNull(resultado.getId(), "El id debe quedar nulo para que la BD lo genere");
        assertSame(entrenadorCompleto, resultado.getEntrenador(), "Debe usar la entidad Entrenador buscada en la BD");
        verify(repositorio).save(clase);
    }

    @Test
    @DisplayName("crear: si entrenador no existe lanza RecursoNoEncontradoException y no guarda")
    void crear_relacionInexistente_lanzaExcepcion() {
        Clase clase = nuevoClase(null);
        when(entrenadorRepositorio.findById(10L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.crear(clase));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("actualizar: guarda con el id de la URL cuando el registro existe")
    void actualizar_existente_guardaConId() {
        Clase cambios = nuevoClase(null);
        when(repositorio.findById(1L)).thenReturn(Optional.of(nuevoClase(1L)));
        Entrenador entrenadorCompleto = referenciaEntrenador(10L);
        when(entrenadorRepositorio.findById(10L)).thenReturn(Optional.of(entrenadorCompleto));
        when(repositorio.save(any(Clase.class))).thenAnswer(inv -> inv.getArgument(0));

        Clase resultado = servicio.actualizar(1L, cambios);

        assertEquals(1L, resultado.getId().longValue());
        assertSame(entrenadorCompleto, resultado.getEntrenador(), "Debe usar la entidad Entrenador buscada en la BD");
        verify(repositorio).save(cambios);
    }

    @Test
    @DisplayName("actualizar: lanza excepción y no guarda si el registro no existe")
    void actualizar_inexistente_lanzaExcepcion() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.actualizar(99L, nuevoClase(null)));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("eliminar: borra el registro cuando existe")
    void eliminar_existente_loBorra() {
        Clase clase = nuevoClase(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(clase));

        servicio.eliminar(1L);

        verify(repositorio).delete(clase);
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
        Clase clase = nuevoClase(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(clase));
        doThrow(new DataIntegrityViolationException("FK")).when(repositorio).delete(clase);

        ConflictoException ex = assertThrows(ConflictoException.class, () -> servicio.eliminar(1L));
        assertTrue(ex.getMessage().contains("registros asociados"));
    }

    private Clase nuevoClase(Long id) {
        Clase clase = new Clase();
        clase.setId(id);
        clase.setEntrenador(referenciaEntrenador(10L));
        return clase;
    }

    private Entrenador referenciaEntrenador(Long id) {
        Entrenador entrenador = new Entrenador();
        entrenador.setId(id);
        return entrenador;
    }
}
