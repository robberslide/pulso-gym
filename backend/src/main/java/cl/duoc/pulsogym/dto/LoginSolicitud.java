package cl.duoc.pulsogym.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginSolicitud(
        @NotBlank(message = "Ingrese su usuario") String nombreUsuario,
        @NotBlank(message = "Ingrese su contraseña") String password) {
}
