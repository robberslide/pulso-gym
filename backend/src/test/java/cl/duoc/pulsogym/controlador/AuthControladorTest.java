package cl.duoc.pulsogym.controlador;

import cl.duoc.pulsogym.dto.LoginRespuesta;
import cl.duoc.pulsogym.dto.LoginSolicitud;
import cl.duoc.pulsogym.excepcion.ManejadorGlobalExcepciones;
import cl.duoc.pulsogym.excepcion.NoAutorizadoException;
import cl.duoc.pulsogym.servicio.UsuarioServicio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControladorTest {

    @Mock
    private UsuarioServicio usuarioServicio;

    @InjectMocks
    private AuthControlador controlador;

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.standaloneSetup(controlador)
                .setControllerAdvice(new ManejadorGlobalExcepciones())
                .build();
    }

    @Test
    @DisplayName("POST /api/auth/login correcto responde 200 con el rol")
    void login_correcto_responde200() throws Exception {
        when(usuarioServicio.login(any(LoginSolicitud.class)))
                .thenReturn(new LoginRespuesta(1L, "admin", "Administrador", "ADMIN", null));

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("ADMIN"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("POST /api/auth/login incorrecto responde 401")
    void login_incorrecto_responde401() throws Exception {
        when(usuarioServicio.login(any(LoginSolicitud.class)))
                .thenThrow(new NoAutorizadoException("Usuario o contraseña incorrectos"));

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"admin\",\"password\":\"mala\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Usuario o contraseña incorrectos"));
    }

    @Test
    @DisplayName("POST /api/auth/login vacío responde 400 sin llamar al servicio")
    void login_vacio_responde400() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest());
        verify(usuarioServicio, never()).login(any());
    }
}
