package cl.duoc.pulsogym.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ReservarSolicitud(
        @NotNull(message = "Debe elegir una clase") Long claseId,
        @NotNull(message = "Debe elegir una fecha") LocalDate fecha) {
}
