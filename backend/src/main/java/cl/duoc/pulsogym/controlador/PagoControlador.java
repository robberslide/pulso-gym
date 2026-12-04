package cl.duoc.pulsogym.controlador;

import cl.duoc.pulsogym.modelo.Pago;
import cl.duoc.pulsogym.servicio.PagoServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagos")
public class PagoControlador {

    private final PagoServicio servicio;

    public PagoControlador(PagoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Pago> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Pago buscarPorId(@PathVariable Long id) {
        return servicio.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pago crear(@Valid @RequestBody Pago pago) {
        return servicio.crear(pago);
    }

    @PutMapping("/{id}")
    public Pago actualizar(@PathVariable Long id, @Valid @RequestBody Pago pago) {
        return servicio.actualizar(id, pago);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
