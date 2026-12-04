package cl.duoc.pulsogym.controlador;

import cl.duoc.pulsogym.dto.*;
import cl.duoc.pulsogym.modelo.*;
import cl.duoc.pulsogym.servicio.PortalServicio;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

// Endpoints del portal del cliente. {socioId} viene de la sesión del cliente en el frontend.
@RestController
@RequestMapping("/api/portal")
public class PortalControlador {

    private final PortalServicio servicio;

    public PortalControlador(PortalServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/{socioId}/perfil")
    public Socio perfil(@PathVariable Long socioId) {
        return servicio.perfil(socioId);
    }

    @PutMapping("/{socioId}/perfil")
    public Socio actualizarPerfil(@PathVariable Long socioId, @Valid @RequestBody PerfilSolicitud datos) {
        return servicio.actualizarPerfil(socioId, datos);
    }

    @PutMapping("/{socioId}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarPassword(@PathVariable Long socioId, @Valid @RequestBody CambioPasswordSolicitud datos) {
        servicio.cambiarPassword(socioId, datos);
    }

    @GetMapping("/{socioId}/membresias")
    public List<Membresia> membresias(@PathVariable Long socioId) {
        return servicio.membresias(socioId);
    }

    @GetMapping("/{socioId}/pagos")
    public List<Pago> pagos(@PathVariable Long socioId) {
        return servicio.pagos(socioId);
    }

    @GetMapping("/{socioId}/reservas")
    public List<Reserva> reservas(@PathVariable Long socioId) {
        return servicio.reservas(socioId);
    }

    @GetMapping("/{socioId}/asistencias")
    public List<Asistencia> asistencias(@PathVariable Long socioId) {
        return servicio.asistencias(socioId);
    }

    @PostMapping("/{socioId}/contratar")
    @ResponseStatus(HttpStatus.CREATED)
    public ContratacionRespuesta contratar(@PathVariable Long socioId, @Valid @RequestBody ContratarSolicitud datos) {
        return servicio.contratar(socioId, datos);
    }

    // Paga el carrito y crea el pedido
    @PostMapping("/{socioId}/pedidos")
    @ResponseStatus(HttpStatus.CREATED)
    public Pedido comprar(@PathVariable Long socioId, @Valid @RequestBody CompraSolicitud datos) {
        return servicio.comprar(socioId, datos);
    }

    @GetMapping("/{socioId}/pedidos")
    public List<Pedido> pedidos(@PathVariable Long socioId) {
        return servicio.pedidos(socioId);
    }

    @PostMapping("/{socioId}/reservas")
    @ResponseStatus(HttpStatus.CREATED)
    public Reserva reservar(@PathVariable Long socioId, @Valid @RequestBody ReservarSolicitud datos) {
        return servicio.reservar(socioId, datos);
    }

    @PutMapping("/{socioId}/reservas/{reservaId}/cancelar")
    public Reserva cancelarReserva(@PathVariable Long socioId, @PathVariable Long reservaId) {
        return servicio.cancelarReserva(socioId, reservaId);
    }

    // GET /api/portal/clases/3/cupos?fecha=2026-12-08
    @GetMapping("/clases/{claseId}/cupos")
    public Map<String, Long> cupos(@PathVariable Long claseId,
                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return Map.of("disponibles", servicio.cuposDisponibles(claseId, fecha));
    }
}
