package cl.duoc.pulsogym.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambioPasswordSolicitud(
        @NotBlank(message = "Ingrese su contraseña actual") String actual,
        @NotBlank(message = "Ingrese la nueva contraseña") @Size(min = 6, message = "Mínimo 6 caracteres") String nueva) {
}
