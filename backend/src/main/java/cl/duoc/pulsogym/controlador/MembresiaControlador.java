package cl.duoc.pulsogym.controlador;

import cl.duoc.pulsogym.modelo.Membresia;
import cl.duoc.pulsogym.servicio.MembresiaServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/membresias")
public class MembresiaControlador {

    private final MembresiaServicio servicio;

    public MembresiaControlador(MembresiaServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Membresia> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Membresia buscarPorId(@PathVariable Long id) {
        return servicio.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Membresia crear(@Valid @RequestBody Membresia membresia) {
        return servicio.crear(membresia);
    }

    @PutMapping("/{id}")
    public Membresia actualizar(@PathVariable Long id, @Valid @RequestBody Membresia membresia) {
        return servicio.actualizar(id, membresia);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
