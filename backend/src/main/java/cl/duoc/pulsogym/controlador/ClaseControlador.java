package cl.duoc.pulsogym.controlador;

import cl.duoc.pulsogym.modelo.Clase;
import cl.duoc.pulsogym.servicio.ClaseServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clases")
public class ClaseControlador {

    private final ClaseServicio servicio;

    public ClaseControlador(ClaseServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Clase> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Clase buscarPorId(@PathVariable Long id) {
        return servicio.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Clase crear(@Valid @RequestBody Clase clase) {
        return servicio.crear(clase);
    }

    @PutMapping("/{id}")
    public Clase actualizar(@PathVariable Long id, @Valid @RequestBody Clase clase) {
        return servicio.actualizar(id, clase);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
