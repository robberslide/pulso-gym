package cl.duoc.pulsogym.controlador;

import cl.duoc.pulsogym.excepcion.ConflictoException;
import cl.duoc.pulsogym.excepcion.ManejadorGlobalExcepciones;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.modelo.Socio;
import cl.duoc.pulsogym.servicio.SocioServicio;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Prueba unitaria del controlador: sin levantar Spring ni la BD, el servicio es un mock
@ExtendWith(MockitoExtension.class)
class SocioControladorTest {

    @Mock
    private SocioServicio servicio;

    @InjectMocks
    private SocioControlador controlador;

    private MockMvc mockMvc;

    private static final String SOCIO_VALIDO = """
            {"rut":"12.345.678-5","nombre":"Ana","apellido":"Rojas",
             "email":"ana@mail.cl","telefono":"+56911112222","fechaNacimiento":"1998-04-12"}
            """;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.standaloneSetup(controlador)
                .setControllerAdvice(new ManejadorGlobalExcepciones())
                .build();
    }

    private Socio socio(Long id, String nombre) {
        Socio s = new Socio();
        s.setId(id);
        s.setNombre(nombre);
        s.setApellido("Rojas");
        s.setRut("12.345.678-5");
        s.setEmail("ana@mail.cl");
        return s;
    }

    @Test
    @DisplayName("GET /api/socios responde 200 con la lista")
    void listar_responde200() throws Exception {
        when(servicio.listar()).thenReturn(List.of(socio(1L, "Ana"), socio(2L, "Diego")));

        mockMvc.perform(get("/api/socios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Ana"));
    }

    @Test
    @DisplayName("GET /api/socios/{id} responde 404 si no existe")
    void buscar_inexistente_responde404() throws Exception {
        when(servicio.buscarPorId(99L)).thenThrow(new RecursoNoEncontradoException("Socio", 99L));

        mockMvc.perform(get("/api/socios/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Socio con id 99 no existe"));
    }

    @Test
    @DisplayName("POST /api/socios responde 201 con datos válidos")
    void crear_valido_responde201() throws Exception {
        when(servicio.crear(any(Socio.class))).thenReturn(socio(1L, "Ana"));

        mockMvc.perform(post("/api/socios").contentType(MediaType.APPLICATION_JSON).content(SOCIO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("POST /api/socios responde 400 y no llama al servicio si faltan datos")
    void crear_invalido_responde400() throws Exception {
        String invalido = """
                {"rut":"","nombre":"Ana","apellido":"Rojas","email":"correo-malo"}
                """;

        mockMvc.perform(post("/api/socios").contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.rut").value("El RUT es obligatorio"))
                .andExpect(jsonPath("$.errores.email").value("El email no es válido"));
        verify(servicio, never()).crear(any());
    }

    @Test
    @DisplayName("PUT /api/socios/{id} responde 200")
    void actualizar_responde200() throws Exception {
        when(servicio.actualizar(eq(1L), any(Socio.class))).thenReturn(socio(1L, "Ana María"));

        mockMvc.perform(put("/api/socios/1").contentType(MediaType.APPLICATION_JSON).content(SOCIO_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana María"));
    }

    @Test
    @DisplayName("DELETE /api/socios/{id} responde 204")
    void eliminar_responde204() throws Exception {
        mockMvc.perform(delete("/api/socios/1"))
                .andExpect(status().isNoContent());
        verify(servicio).eliminar(1L);
    }

    @Test
    @DisplayName("DELETE /api/socios/{id} responde 409 si tiene registros asociados")
    void eliminar_conAsociados_responde409() throws Exception {
        doThrow(new ConflictoException("El socio no se puede eliminar porque tiene registros asociados"))
                .when(servicio).eliminar(1L);

        mockMvc.perform(delete("/api/socios/1"))
                .andExpect(status().isConflict());
    }
}
