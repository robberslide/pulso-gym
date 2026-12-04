package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.dto.LoginRespuesta;
import cl.duoc.pulsogym.dto.LoginSolicitud;
import cl.duoc.pulsogym.excepcion.ConflictoException;
import cl.duoc.pulsogym.excepcion.DatosInvalidosException;
import cl.duoc.pulsogym.excepcion.NoAutorizadoException;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.modelo.Usuario;
import cl.duoc.pulsogym.repositorio.UsuarioRepositorio;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioServicio {

    private static final int LARGO_MINIMO_PASSWORD = 6;

    private final UsuarioRepositorio repositorio;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServicio(UsuarioRepositorio repositorio, PasswordEncoder passwordEncoder) {
        this.repositorio = repositorio;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listar() {
        return repositorio.findAll();
    }

    public Usuario buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }

    @Transactional
    public Usuario crear(Usuario usuario) {
        if (usuario.getPassword() == null || usuario.getPassword().length() < LARGO_MINIMO_PASSWORD) {
            throw new DatosInvalidosException("password", "La contraseña debe tener al menos 6 caracteres");
        }
        usuario.setId(null);
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        return repositorio.save(usuario);
    }

    @Transactional
    public Usuario actualizar(Long id, Usuario usuario) {
        Usuario existente = buscarPorId(id);
        usuario.setId(id);
        usuario.setSocio(existente.getSocio()); // el vínculo con el socio no se cambia desde aquí
        String nueva = usuario.getPassword();
        if (nueva == null || nueva.isBlank()) {
            // Si no se envía contraseña, se mantiene la actual
            usuario.setPassword(existente.getPassword());
        } else if (nueva.length() < LARGO_MINIMO_PASSWORD) {
            throw new DatosInvalidosException("password", "La contraseña debe tener al menos 6 caracteres");
        } else {
            usuario.setPassword(passwordEncoder.encode(nueva));
        }
        return repositorio.save(usuario);
    }

    public void eliminar(Long id) {
        Usuario existente = buscarPorId(id);
        if ("ADMIN".equals(existente.getRol()) && repositorio.countByRol("ADMIN") <= 1) {
            throw new ConflictoException("No se puede eliminar el único administrador");
        }
        repositorio.delete(existente);
    }

    // Verifica usuario y contraseña; si son correctos devuelve los datos de la sesión
    public LoginRespuesta login(LoginSolicitud solicitud) {
        Usuario usuario = repositorio.findByNombreUsuario(solicitud.nombreUsuario())
                .orElseThrow(() -> new NoAutorizadoException("Usuario o contraseña incorrectos"));
        if (!passwordEncoder.matches(solicitud.password(), usuario.getPassword())) {
            throw new NoAutorizadoException("Usuario o contraseña incorrectos");
        }
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new NoAutorizadoException("El usuario está desactivado");
        }
        return LoginRespuesta.desde(usuario);
    }
}
