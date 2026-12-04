package cl.duoc.pulsogym.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// El administrador solo puede cambiar el estado y el método de pago de un pedido
public record PedidoActualizacion(
        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "PAGADO|ANULADO", message = "Estado inválido") String estado,
        @NotBlank(message = "El método de pago es obligatorio")
        @Pattern(regexp = "EFECTIVO|DEBITO|CREDITO|TRANSFERENCIA", message = "Método inválido") String metodoPago) {
}
