package cl.duoc.pulsogym.controlador;

import cl.duoc.pulsogym.dto.LoginRespuesta;
import cl.duoc.pulsogym.dto.LoginSolicitud;
import cl.duoc.pulsogym.dto.RegistroSolicitud;
import cl.duoc.pulsogym.servicio.PortalServicio;
import org.springframework.http.HttpStatus;
import cl.duoc.pulsogym.servicio.UsuarioServicio;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthControlador {

    private final UsuarioServicio usuarioServicio;
    private final PortalServicio portalServicio;

    public AuthControlador(UsuarioServicio usuarioServicio, PortalServicio portalServicio) {
        this.usuarioServicio = usuarioServicio;
        this.portalServicio = portalServicio;
    }

    // POST /api/auth/login  {"nombreUsuario":"admin","password":"admin123"}
    @PostMapping("/login")
    public LoginRespuesta login(@Valid @RequestBody LoginSolicitud solicitud) {
        return usuarioServicio.login(solicitud);
    }

    // POST /api/auth/registro: crea el socio y su cuenta de cliente, y deja la sesión iniciada
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public LoginRespuesta registro(@Valid @RequestBody RegistroSolicitud datos) {
        return portalServicio.registrar(datos);
    }
}
