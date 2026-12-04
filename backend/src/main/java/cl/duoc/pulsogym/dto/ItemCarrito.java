package cl.duoc.pulsogym.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemCarrito(
        @NotNull(message = "Falta el plan") Long planId,
        @NotNull(message = "Falta la cantidad")
        @Min(value = 1, message = "La cantidad mínima es 1")
        @Max(value = 12, message = "La cantidad máxima es 12") Integer cantidad) {
}
