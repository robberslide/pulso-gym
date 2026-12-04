package cl.duoc.pulsogym.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilSolicitud(
        @NotBlank(message = "El email es obligatorio") @Email(message = "El email no es válido") String email,
        @Size(max = 20, message = "Máximo 20 caracteres") String telefono) {
}
