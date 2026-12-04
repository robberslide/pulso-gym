package cl.duoc.pulsogym.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ContratarSolicitud(
        @NotNull(message = "Debe elegir un plan") Long planId,
        @NotBlank(message = "Debe elegir un método de pago")
        @Pattern(regexp = "DEBITO|CREDITO|TRANSFERENCIA", message = "Método de pago inválido") String metodoPago) {
}
