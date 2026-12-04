package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.dto.LoginRespuesta;
import cl.duoc.pulsogym.dto.LoginSolicitud;
import cl.duoc.pulsogym.excepcion.ConflictoException;
import cl.duoc.pulsogym.excepcion.DatosInvalidosException;
import cl.duoc.pulsogym.excepcion.NoAutorizadoException;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.modelo.Usuario;
import cl.duoc.pulsogym.repositorio.UsuarioRepositorio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServicioTest {

    @Mock
    private UsuarioRepositorio repositorio;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioServicio servicio;

    private Usuario usuario(Long id, String rol, String password, boolean activo) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNombreUsuario("admin");
        u.setNombre("Administrador");
        u.setRol(rol);
        u.setPassword(password);
        u.setActivo(activo);
        return u;
    }

    @Test
    @DisplayName("listar: devuelve todos los usuarios")
    void listar_devuelveTodos() {
        when(repositorio.findAll()).thenReturn(List.of(usuario(1L, "ADMIN", "x", true)));

        assertEquals(1, servicio.listar().size());
    }

    @Test
    @DisplayName("buscarPorId: lanza excepción si no existe")
    void buscarPorId_inexistente_lanzaExcepcion() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.buscarPorId(99L));
    }

    @Test
    @DisplayName("crear: encripta la contraseña antes de guardar")
    void crear_encriptaPassword() {
        Usuario nuevo = usuario(null, "RECEPCION", "secreta123", true);
        when(passwordEncoder.encode("secreta123")).thenReturn("$2a$hash");
        when(repositorio.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado = servicio.crear(nuevo);

        assertEquals("$2a$hash", resultado.getPassword());
        assertNull(resultado.getId());
    }

    @Test
    @DisplayName("crear: rechaza contraseñas de menos de 6 caracteres")
    void crear_passwordCorta_lanzaExcepcion() {
        Usuario nuevo = usuario(null, "RECEPCION", "123", true);

        DatosInvalidosException ex = assertThrows(DatosInvalidosException.class, () -> servicio.crear(nuevo));
        assertTrue(ex.getErrores().containsKey("password"));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("actualizar: sin contraseña nueva mantiene la actual")
    void actualizar_sinPassword_mantieneLaActual() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(usuario(1L, "ADMIN", "$2a$actual", true)));
        when(repositorio.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado = servicio.actualizar(1L, usuario(null, "ADMIN", null, true));

        assertEquals("$2a$actual", resultado.getPassword());
        assertEquals(1L, resultado.getId().longValue());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    @DisplayName("actualizar: con contraseña nueva la encripta")
    void actualizar_conPassword_laEncripta() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(usuario(1L, "ADMIN", "$2a$actual", true)));
        when(passwordEncoder.encode("nueva123")).thenReturn("$2a$nueva");
        when(repositorio.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado = servicio.actualizar(1L, usuario(null, "ADMIN", "nueva123", true));

        assertEquals("$2a$nueva", resultado.getPassword());
    }

    @Test
    @DisplayName("eliminar: no permite borrar al único administrador")
    void eliminar_unicoAdmin_lanzaConflicto() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(usuario(1L, "ADMIN", "x", true)));
        when(repositorio.countByRol("ADMIN")).thenReturn(1L);

        assertThrows(ConflictoException.class, () -> servicio.eliminar(1L));
        verify(repositorio, never()).delete(any());
    }

    @Test
    @DisplayName("eliminar: borra un usuario de recepción")
    void eliminar_recepcion_loBorra() {
        Usuario recepcion = usuario(2L, "RECEPCION", "x", true);
        when(repositorio.findById(2L)).thenReturn(Optional.of(recepcion));

        servicio.eliminar(2L);

        verify(repositorio).delete(recepcion);
    }

    @Test
    @DisplayName("login: con credenciales correctas devuelve los datos sin contraseña")
    void login_correcto_devuelveSesion() {
        when(repositorio.findByNombreUsuario("admin")).thenReturn(Optional.of(usuario(1L, "ADMIN", "$2a$hash", true)));
        when(passwordEncoder.matches("admin123", "$2a$hash")).thenReturn(true);

        LoginRespuesta sesion = servicio.login(new LoginSolicitud("admin", "admin123"));

        assertEquals("ADMIN", sesion.rol());
        assertEquals("admin", sesion.nombreUsuario());
    }

    @Test
    @DisplayName("login: contraseña incorrecta lanza NoAutorizadoException")
    void login_passwordIncorrecta_lanzaExcepcion() {
        when(repositorio.findByNombreUsuario("admin")).thenReturn(Optional.of(usuario(1L, "ADMIN", "$2a$hash", true)));
        when(passwordEncoder.matches("mala", "$2a$hash")).thenReturn(false);

        assertThrows(NoAutorizadoException.class, () -> servicio.login(new LoginSolicitud("admin", "mala")));
    }

    @Test
    @DisplayName("login: usuario inexistente lanza NoAutorizadoException")
    void login_usuarioInexistente_lanzaExcepcion() {
        when(repositorio.findByNombreUsuario("nadie")).thenReturn(Optional.empty());

        assertThrows(NoAutorizadoException.class, () -> servicio.login(new LoginSolicitud("nadie", "x")));
    }

    @Test
    @DisplayName("login: usuario desactivado no puede entrar")
    void login_usuarioInactivo_lanzaExcepcion() {
        when(repositorio.findByNombreUsuario("admin")).thenReturn(Optional.of(usuario(1L, "ADMIN", "$2a$hash", false)));
        when(passwordEncoder.matches("admin123", "$2a$hash")).thenReturn(true);

        NoAutorizadoException ex = assertThrows(NoAutorizadoException.class,
                () -> servicio.login(new LoginSolicitud("admin", "admin123")));
        assertEquals("El usuario está desactivado", ex.getMessage());
    }
}
