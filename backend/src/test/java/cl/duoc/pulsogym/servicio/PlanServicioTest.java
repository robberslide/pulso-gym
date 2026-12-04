package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.excepcion.ConflictoException;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.modelo.Plan;
import cl.duoc.pulsogym.repositorio.PlanRepositorio;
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
class PlanServicioTest {

    @Mock
    private PlanRepositorio repositorio;

    @InjectMocks
    private PlanServicio servicio;

    @Test
    @DisplayName("listar: devuelve todos los registros del repositorio")
    void listar_devuelveTodos() {
        when(repositorio.findAll()).thenReturn(List.of(nuevoPlan(1L), nuevoPlan(2L)));

        List<Plan> resultado = servicio.listar();

        assertEquals(2, resultado.size());
        verify(repositorio).findAll();
    }

    @Test
    @DisplayName("buscarPorId: devuelve el registro cuando existe")
    void buscarPorId_existente_loDevuelve() {
        Plan plan = nuevoPlan(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(plan));

        assertSame(plan, servicio.buscarPorId(1L));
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
        Plan plan = nuevoPlan(55L);
        when(repositorio.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));

        Plan resultado = servicio.crear(plan);

        assertNull(resultado.getId(), "El id debe quedar nulo para que la BD lo genere");
        verify(repositorio).save(plan);
    }

    @Test
    @DisplayName("actualizar: guarda con el id de la URL cuando el registro existe")
    void actualizar_existente_guardaConId() {
        Plan cambios = nuevoPlan(null);
        when(repositorio.findById(1L)).thenReturn(Optional.of(nuevoPlan(1L)));
        when(repositorio.save(any(Plan.class))).thenAnswer(inv -> inv.getArgument(0));

        Plan resultado = servicio.actualizar(1L, cambios);

        assertEquals(1L, resultado.getId().longValue());
        verify(repositorio).save(cambios);
    }

    @Test
    @DisplayName("actualizar: lanza excepción y no guarda si el registro no existe")
    void actualizar_inexistente_lanzaExcepcion() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.actualizar(99L, nuevoPlan(null)));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("eliminar: borra el registro cuando existe")
    void eliminar_existente_loBorra() {
        Plan plan = nuevoPlan(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(plan));

        servicio.eliminar(1L);

        verify(repositorio).delete(plan);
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
        Plan plan = nuevoPlan(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(plan));
        doThrow(new DataIntegrityViolationException("FK")).when(repositorio).delete(plan);

        ConflictoException ex = assertThrows(ConflictoException.class, () -> servicio.eliminar(1L));
        assertTrue(ex.getMessage().contains("registros asociados"));
    }

    private Plan nuevoPlan(Long id) {
        Plan plan = new Plan();
        plan.setId(id);
        return plan;
    }
}
