package cl.duoc.pulsogym.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record RegistroSolicitud(
        @NotBlank(message = "El RUT es obligatorio") @Size(max = 12, message = "Máximo 12 caracteres") String rut,
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotBlank(message = "El apellido es obligatorio") String apellido,
        @NotBlank(message = "El email es obligatorio") @Email(message = "El email no es válido") String email,
        @Size(max = 20, message = "Máximo 20 caracteres") String telefono,
        @Past(message = "La fecha de nacimiento debe ser pasada") LocalDate fechaNacimiento,
        @NotBlank(message = "La contraseña es obligatoria") @Size(min = 6, message = "Mínimo 6 caracteres") String password) {
}
