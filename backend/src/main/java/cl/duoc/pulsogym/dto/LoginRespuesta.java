package cl.duoc.pulsogym.dto;

import cl.duoc.pulsogym.modelo.Usuario;

// Datos del usuario que se devuelven al iniciar sesión (sin la contraseña)
public record LoginRespuesta(Long id, String nombreUsuario, String nombre, String rol, Long socioId) {

    public static LoginRespuesta desde(Usuario usuario) {
        return new LoginRespuesta(usuario.getId(), usuario.getNombreUsuario(), usuario.getNombre(), usuario.getRol(),
                usuario.getSocio() != null ? usuario.getSocio().getId() : null);
    }
}
