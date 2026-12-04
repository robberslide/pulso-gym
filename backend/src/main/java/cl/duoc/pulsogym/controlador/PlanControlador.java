package cl.duoc.pulsogym.controlador;

import cl.duoc.pulsogym.modelo.Plan;
import cl.duoc.pulsogym.servicio.PlanServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/planes")
public class PlanControlador {

    private final PlanServicio servicio;

    public PlanControlador(PlanServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Plan> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Plan buscarPorId(@PathVariable Long id) {
        return servicio.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Plan crear(@Valid @RequestBody Plan plan) {
        return servicio.crear(plan);
    }

    @PutMapping("/{id}")
    public Plan actualizar(@PathVariable Long id, @Valid @RequestBody Plan plan) {
        return servicio.actualizar(id, plan);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
