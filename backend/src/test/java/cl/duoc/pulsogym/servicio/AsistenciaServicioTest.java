package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.excepcion.ConflictoException;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.modelo.Asistencia;
import cl.duoc.pulsogym.modelo.Clase;
import cl.duoc.pulsogym.modelo.Socio;
import cl.duoc.pulsogym.repositorio.AsistenciaRepositorio;
import cl.duoc.pulsogym.repositorio.ClaseRepositorio;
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
class AsistenciaServicioTest {

    @Mock
    private AsistenciaRepositorio repositorio;

    @Mock
    private ClaseRepositorio claseRepositorio;

    @Mock
    private SocioRepositorio socioRepositorio;

    @InjectMocks
    private AsistenciaServicio servicio;

    @Test
    @DisplayName("listar: devuelve todos los registros del repositorio")
    void listar_devuelveTodos() {
        when(repositorio.findAll()).thenReturn(List.of(nuevoAsistencia(1L), nuevoAsistencia(2L)));

        List<Asistencia> resultado = servicio.listar();

        assertEquals(2, resultado.size());
        verify(repositorio).findAll();
    }

    @Test
    @DisplayName("buscarPorId: devuelve el registro cuando existe")
    void buscarPorId_existente_loDevuelve() {
        Asistencia asistencia = nuevoAsistencia(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(asistencia));

        assertSame(asistencia, servicio.buscarPorId(1L));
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
        Asistencia asistencia = nuevoAsistencia(55L);
        Clase claseCompleto = referenciaClase(10L);
        when(claseRepositorio.findById(10L)).thenReturn(Optional.of(claseCompleto));
        Socio socioCompleto = referenciaSocio(10L);
        when(socioRepositorio.findById(10L)).thenReturn(Optional.of(socioCompleto));
        when(repositorio.save(any(Asistencia.class))).thenAnswer(inv -> inv.getArgument(0));

        Asistencia resultado = servicio.crear(asistencia);

        assertNull(resultado.getId(), "El id debe quedar nulo para que la BD lo genere");
        assertSame(socioCompleto, resultado.getSocio(), "Debe usar la entidad Socio buscada en la BD");
        assertSame(claseCompleto, resultado.getClase(), "Debe usar la entidad Clase buscada en la BD");
        verify(repositorio).save(asistencia);
    }

    @Test
    @DisplayName("crear: si socio no existe lanza RecursoNoEncontradoException y no guarda")
    void crear_relacionInexistente_lanzaExcepcion() {
        Asistencia asistencia = nuevoAsistencia(null);
        when(socioRepositorio.findById(10L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.crear(asistencia));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("actualizar: guarda con el id de la URL cuando el registro existe")
    void actualizar_existente_guardaConId() {
        Asistencia cambios = nuevoAsistencia(null);
        when(repositorio.findById(1L)).thenReturn(Optional.of(nuevoAsistencia(1L)));
        Clase claseCompleto = referenciaClase(10L);
        when(claseRepositorio.findById(10L)).thenReturn(Optional.of(claseCompleto));
        Socio socioCompleto = referenciaSocio(10L);
        when(socioRepositorio.findById(10L)).thenReturn(Optional.of(socioCompleto));
        when(repositorio.save(any(Asistencia.class))).thenAnswer(inv -> inv.getArgument(0));

        Asistencia resultado = servicio.actualizar(1L, cambios);

        assertEquals(1L, resultado.getId().longValue());
        assertSame(socioCompleto, resultado.getSocio(), "Debe usar la entidad Socio buscada en la BD");
        assertSame(claseCompleto, resultado.getClase(), "Debe usar la entidad Clase buscada en la BD");
        verify(repositorio).save(cambios);
    }

    @Test
    @DisplayName("actualizar: lanza excepción y no guarda si el registro no existe")
    void actualizar_inexistente_lanzaExcepcion() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.actualizar(99L, nuevoAsistencia(null)));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("eliminar: borra el registro cuando existe")
    void eliminar_existente_loBorra() {
        Asistencia asistencia = nuevoAsistencia(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(asistencia));

        servicio.eliminar(1L);

        verify(repositorio).delete(asistencia);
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
        Asistencia asistencia = nuevoAsistencia(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(asistencia));
        doThrow(new DataIntegrityViolationException("FK")).when(repositorio).delete(asistencia);

        ConflictoException ex = assertThrows(ConflictoException.class, () -> servicio.eliminar(1L));
        assertTrue(ex.getMessage().contains("registros asociados"));
    }

    private Asistencia nuevoAsistencia(Long id) {
        Asistencia asistencia = new Asistencia();
        asistencia.setId(id);
        asistencia.setSocio(referenciaSocio(10L));
        asistencia.setClase(referenciaClase(10L));
        return asistencia;
    }

    private Clase referenciaClase(Long id) {
        Clase clase = new Clase();
        clase.setId(id);
        return clase;
    }

    private Socio referenciaSocio(Long id) {
        Socio socio = new Socio();
        socio.setId(id);
        return socio;
    }
}
