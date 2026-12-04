package cl.duoc.pulsogym.controlador;

import cl.duoc.pulsogym.modelo.Entrenador;
import cl.duoc.pulsogym.servicio.EntrenadorServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/entrenadores")
public class EntrenadorControlador {

    private final EntrenadorServicio servicio;

    public EntrenadorControlador(EntrenadorServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Entrenador> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Entrenador buscarPorId(@PathVariable Long id) {
        return servicio.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Entrenador crear(@Valid @RequestBody Entrenador entrenador) {
        return servicio.crear(entrenador);
    }

    @PutMapping("/{id}")
    public Entrenador actualizar(@PathVariable Long id, @Valid @RequestBody Entrenador entrenador) {
        return servicio.actualizar(id, entrenador);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
