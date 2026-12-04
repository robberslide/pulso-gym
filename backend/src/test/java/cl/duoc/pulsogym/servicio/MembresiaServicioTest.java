package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.excepcion.ConflictoException;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.modelo.Membresia;
import cl.duoc.pulsogym.modelo.Plan;
import cl.duoc.pulsogym.modelo.Socio;
import cl.duoc.pulsogym.repositorio.MembresiaRepositorio;
import cl.duoc.pulsogym.repositorio.PlanRepositorio;
import cl.duoc.pulsogym.repositorio.SocioRepositorio;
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
class MembresiaServicioTest {

    @Mock
    private MembresiaRepositorio repositorio;

    @Mock
    private PlanRepositorio planRepositorio;

    @Mock
    private SocioRepositorio socioRepositorio;

    @InjectMocks
    private MembresiaServicio servicio;

    @Test
    @DisplayName("listar: devuelve todos los registros del repositorio")
    void listar_devuelveTodos() {
        when(repositorio.findAll()).thenReturn(List.of(nuevoMembresia(1L), nuevoMembresia(2L)));

        List<Membresia> resultado = servicio.listar();

        assertEquals(2, resultado.size());
        verify(repositorio).findAll();
    }

    @Test
    @DisplayName("buscarPorId: devuelve el registro cuando existe")
    void buscarPorId_existente_loDevuelve() {
        Membresia membresia = nuevoMembresia(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(membresia));

        assertSame(membresia, servicio.buscarPorId(1L));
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
        Membresia membresia = nuevoMembresia(55L);
        Plan planCompleto = referenciaPlan(10L);
        when(planRepositorio.findById(10L)).thenReturn(Optional.of(planCompleto));
        Socio socioCompleto = referenciaSocio(10L);
        when(socioRepositorio.findById(10L)).thenReturn(Optional.of(socioCompleto));
        when(repositorio.save(any(Membresia.class))).thenAnswer(inv -> inv.getArgument(0));

        Membresia resultado = servicio.crear(membresia);

        assertNull(resultado.getId(), "El id debe quedar nulo para que la BD lo genere");
        assertSame(socioCompleto, resultado.getSocio(), "Debe usar la entidad Socio buscada en la BD");
        assertSame(planCompleto, resultado.getPlan(), "Debe usar la entidad Plan buscada en la BD");
        verify(repositorio).save(membresia);
    }

    @Test
    @DisplayName("crear: si socio no existe lanza RecursoNoEncontradoException y no guarda")
    void crear_relacionInexistente_lanzaExcepcion() {
        Membresia membresia = nuevoMembresia(null);
        when(socioRepositorio.findById(10L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.crear(membresia));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("actualizar: guarda con el id de la URL cuando el registro existe")
    void actualizar_existente_guardaConId() {
        Membresia cambios = nuevoMembresia(null);
        when(repositorio.findById(1L)).thenReturn(Optional.of(nuevoMembresia(1L)));
        Plan planCompleto = referenciaPlan(10L);
        when(planRepositorio.findById(10L)).thenReturn(Optional.of(planCompleto));
        Socio socioCompleto = referenciaSocio(10L);
        when(socioRepositorio.findById(10L)).thenReturn(Optional.of(socioCompleto));
        when(repositorio.save(any(Membresia.class))).thenAnswer(inv -> inv.getArgument(0));

        Membresia resultado = servicio.actualizar(1L, cambios);

        assertEquals(1L, resultado.getId().longValue());
        assertSame(socioCompleto, resultado.getSocio(), "Debe usar la entidad Socio buscada en la BD");
        assertSame(planCompleto, resultado.getPlan(), "Debe usar la entidad Plan buscada en la BD");
        verify(repositorio).save(cambios);
    }

    @Test
    @DisplayName("actualizar: lanza excepción y no guarda si el registro no existe")
    void actualizar_inexistente_lanzaExcepcion() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.actualizar(99L, nuevoMembresia(null)));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("eliminar: borra el registro cuando existe")
    void eliminar_existente_loBorra() {
        Membresia membresia = nuevoMembresia(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(membresia));

        servicio.eliminar(1L);

        verify(repositorio).delete(membresia);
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
        Membresia membresia = nuevoMembresia(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(membresia));
        doThrow(new DataIntegrityViolationException("FK")).when(repositorio).delete(membresia);

        ConflictoException ex = assertThrows(ConflictoException.class, () -> servicio.eliminar(1L));
        assertTrue(ex.getMessage().contains("registros asociados"));
    }

    private Membresia nuevoMembresia(Long id) {
        Membresia membresia = new Membresia();
        membresia.setId(id);
        membresia.setSocio(referenciaSocio(10L));
        membresia.setPlan(referenciaPlan(10L));
        return membresia;
    }

    private Plan referenciaPlan(Long id) {
        Plan plan = new Plan();
        plan.setId(id);
        return plan;
    }

    private Socio referenciaSocio(Long id) {
        Socio socio = new Socio();
        socio.setId(id);
        return socio;
    }
}
