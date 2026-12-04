package cl.duoc.pulsogym.dto;

import cl.duoc.pulsogym.modelo.Membresia;
import cl.duoc.pulsogym.modelo.Pago;

public record ContratacionRespuesta(Membresia membresia, Pago pago, boolean esRenovacion) {
}
