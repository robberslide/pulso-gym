package cl.duoc.pulsogym.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

import java.util.List;

// Lo que envía el carrito al pagar
public record CompraSolicitud(
        @NotEmpty(message = "El carrito está vacío") List<@Valid ItemCarrito> items,
        @NotBlank(message = "Debe elegir un método de pago")
        @Pattern(regexp = "DEBITO|CREDITO|TRANSFERENCIA", message = "Método de pago inválido") String metodoPago) {
}
