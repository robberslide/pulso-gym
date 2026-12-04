package cl.duoc.pulsogym.controlador;

import cl.duoc.pulsogym.modelo.Asistencia;
import cl.duoc.pulsogym.servicio.AsistenciaServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/asistencias")
public class AsistenciaControlador {

    private final AsistenciaServicio servicio;

    public AsistenciaControlador(AsistenciaServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Asistencia> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Asistencia buscarPorId(@PathVariable Long id) {
        return servicio.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Asistencia crear(@Valid @RequestBody Asistencia asistencia) {
        return servicio.crear(asistencia);
    }

    @PutMapping("/{id}")
    public Asistencia actualizar(@PathVariable Long id, @Valid @RequestBody Asistencia asistencia) {
        return servicio.actualizar(id, asistencia);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
