package cl.duoc.pulsogym.controlador;

import cl.duoc.pulsogym.modelo.Socio;
import cl.duoc.pulsogym.servicio.SocioServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/socios")
public class SocioControlador {

    private final SocioServicio servicio;

    public SocioControlador(SocioServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Socio> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public Socio buscarPorId(@PathVariable Long id) {
        return servicio.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Socio crear(@Valid @RequestBody Socio socio) {
        return servicio.crear(socio);
    }

    @PutMapping("/{id}")
    public Socio actualizar(@PathVariable Long id, @Valid @RequestBody Socio socio) {
        return servicio.actualizar(id, socio);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
