package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.dto.*;
import cl.duoc.pulsogym.excepcion.ConflictoException;
import cl.duoc.pulsogym.excepcion.NoAutorizadoException;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.excepcion.ReglaNegocioException;
import cl.duoc.pulsogym.modelo.*;
import cl.duoc.pulsogym.repositorio.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PortalServicioTest {

    @Mock private SocioRepositorio socioRepositorio;
    @Mock private UsuarioRepositorio usuarioRepositorio;
    @Mock private PlanRepositorio planRepositorio;
    @Mock private MembresiaRepositorio membresiaRepositorio;
    @Mock private PagoRepositorio pagoRepositorio;
    @Mock private ClaseRepositorio claseRepositorio;
    @Mock private ReservaRepositorio reservaRepositorio;
    @Mock private AsistenciaRepositorio asistenciaRepositorio;
    @Mock private PedidoRepositorio pedidoRepositorio;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PortalServicio servicio;

    private static final Long SOCIO_ID = 1L;
    private final LocalDate hoy = LocalDate.now();

    // ---------- datos de apoyo ----------

    private Socio socio() {
        Socio s = new Socio();
        s.setId(SOCIO_ID);
        s.setNombre("Ana");
        s.setApellido("Rojas");
        s.setEmail("ana@mail.cl");
        return s;
    }

    private Plan plan(Long id, int precio, int meses, boolean incluyeClases) {
        Plan p = new Plan();
        p.setId(id);
        p.setNombre("Plan " + id);
        p.setPrecioMensual(precio);
        p.setDuracionMeses(meses);
        p.setIncluyeClases(incluyeClases);
        return p;
    }

    private Membresia membresia(Plan plan, LocalDate inicio, LocalDate fin, String estado) {
        Membresia m = new Membresia();
        m.setSocio(socio());
        m.setPlan(plan);
        m.setFechaInicio(inicio);
        m.setFechaFin(fin);
        m.setEstado(estado);
        return m;
    }

    private String diaDe(LocalDate fecha) {
        return switch (fecha.getDayOfWeek()) {
            case MONDAY -> "LUNES";
            case TUESDAY -> "MARTES";
            case WEDNESDAY -> "MIERCOLES";
            case THURSDAY -> "JUEVES";
            case FRIDAY -> "VIERNES";
            case SATURDAY -> "SABADO";
            case SUNDAY -> "DOMINGO";
        };
    }

    private Clase clase(String dia, int cupo) {
        Clase c = new Clase();
        c.setId(5L);
        c.setNombre("Spinning");
        c.setDiaSemana(dia);
        c.setCupoMaximo(cupo);
        return c;
    }

    private Reserva reserva(Long socioId, LocalDate fecha, String estado) {
        Socio s = socio();
        s.setId(socioId);
        Reserva r = new Reserva();
        r.setId(9L);
        r.setSocio(s);
        r.setFecha(fecha);
        r.setEstado(estado);
        return r;
    }

    private RegistroSolicitud registro() {
        return new RegistroSolicitud("11.111.111-1", "Luis", "Pérez", "Luis@Mail.cl", "+569", LocalDate.of(2000, 1, 1), "clave123");
    }

    // ---------- registro ----------

    @Test
    @DisplayName("registrar: crea el socio y una cuenta CLIENTE con la contraseña encriptada")
    void registrar_creaSocioYCuentaCliente() {
        when(socioRepositorio.existsByRut("11.111.111-1")).thenReturn(false);
        when(socioRepositorio.existsByEmail("luis@mail.cl")).thenReturn(false);
        when(usuarioRepositorio.existsByNombreUsuario("luis@mail.cl")).thenReturn(false);
        when(socioRepositorio.save(any(Socio.class))).thenAnswer(inv -> {
            Socio s = inv.getArgument(0);
            s.setId(7L);
            return s;
        });
        when(passwordEncoder.encode("clave123")).thenReturn("$2a$hash");
        when(usuarioRepositorio.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        LoginRespuesta sesion = servicio.registrar(registro());

        assertEquals("CLIENTE", sesion.rol());
        assertEquals(7L, sesion.socioId().longValue());
        assertEquals("luis@mail.cl", sesion.nombreUsuario(), "El email se guarda en minúsculas y es el usuario");
        verify(passwordEncoder).encode("clave123");
    }

    @Test
    @DisplayName("registrar: rechaza un RUT ya registrado")
    void registrar_rutDuplicado_lanzaConflicto() {
        when(socioRepositorio.existsByRut("11.111.111-1")).thenReturn(true);

        assertThrows(ConflictoException.class, () -> servicio.registrar(registro()));
        verify(socioRepositorio, never()).save(any());
    }

    @Test
    @DisplayName("registrar: rechaza un email ya usado")
    void registrar_emailDuplicado_lanzaConflicto() {
        when(socioRepositorio.existsByRut("11.111.111-1")).thenReturn(false);
        when(socioRepositorio.existsByEmail("luis@mail.cl")).thenReturn(true);

        ConflictoException ex = assertThrows(ConflictoException.class, () -> servicio.registrar(registro()));
        assertTrue(ex.getMessage().contains("email"));
    }

    // ---------- contratar ----------

    @Test
    @DisplayName("contratar: sin membresía vigente parte hoy y cobra precio x meses")
    void contratar_sinVigente_empiezaHoy() {
        Plan full = plan(2L, 29990, 1, true);
        when(socioRepositorio.findById(SOCIO_ID)).thenReturn(Optional.of(socio()));
        when(planRepositorio.findById(2L)).thenReturn(Optional.of(full));
        when(membresiaRepositorio.findBySocioIdOrderByFechaInicioDesc(SOCIO_ID)).thenReturn(List.of());
        when(membresiaRepositorio.save(any(Membresia.class))).thenAnswer(inv -> inv.getArgument(0));
        when(pagoRepositorio.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));

        ContratacionRespuesta r = servicio.contratar(SOCIO_ID, new ContratarSolicitud(2L, "DEBITO"));

        assertFalse(r.esRenovacion());
        assertEquals(hoy, r.membresia().getFechaInicio());
        assertEquals(hoy.plusMonths(1).minusDays(1), r.membresia().getFechaFin());
        assertEquals("ACTIVA", r.membresia().getEstado());
        assertEquals(29990, r.pago().getMonto().intValue());
        assertEquals("DEBITO", r.pago().getMetodoPago());
    }

    @Test
    @DisplayName("contratar: con membresía vigente renueva desde el día siguiente al término")
    void contratar_conVigente_renuevaDesdeFin() {
        Plan anual = plan(3L, 24990, 12, true);
        LocalDate finActual = hoy.plusDays(10);
        when(socioRepositorio.findById(SOCIO_ID)).thenReturn(Optional.of(socio()));
        when(planRepositorio.findById(3L)).thenReturn(Optional.of(anual));
        when(membresiaRepositorio.findBySocioIdOrderByFechaInicioDesc(SOCIO_ID))
                .thenReturn(List.of(membresia(plan(2L, 29990, 1, true), hoy.minusDays(20), finActual, "ACTIVA")));
        when(membresiaRepositorio.save(any(Membresia.class))).thenAnswer(inv -> inv.getArgument(0));
        when(pagoRepositorio.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));

        ContratacionRespuesta r = servicio.contratar(SOCIO_ID, new ContratarSolicitud(3L, "CREDITO"));

        assertTrue(r.esRenovacion());
        assertEquals(finActual.plusDays(1), r.membresia().getFechaInicio());
        assertEquals(24990 * 12, r.pago().getMonto().intValue());
    }

    @Test
    @DisplayName("contratar: una membresía vencida no cuenta como vigente")
    void contratar_membresiaVencida_empiezaHoy() {
        when(socioRepositorio.findById(SOCIO_ID)).thenReturn(Optional.of(socio()));
        when(planRepositorio.findById(2L)).thenReturn(Optional.of(plan(2L, 29990, 1, true)));
        when(membresiaRepositorio.findBySocioIdOrderByFechaInicioDesc(SOCIO_ID))
                .thenReturn(List.of(membresia(plan(1L, 19990, 1, false), hoy.minusMonths(2), hoy.minusMonths(1), "VENCIDA")));
        when(membresiaRepositorio.save(any(Membresia.class))).thenAnswer(inv -> inv.getArgument(0));
        when(pagoRepositorio.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));

        ContratacionRespuesta r = servicio.contratar(SOCIO_ID, new ContratarSolicitud(2L, "TRANSFERENCIA"));

        assertFalse(r.esRenovacion());
        assertEquals(hoy, r.membresia().getFechaInicio());
    }

    @Test
    @DisplayName("contratar: plan inexistente lanza 404 y no cobra")
    void contratar_planInexistente_lanzaExcepcion() {
        when(socioRepositorio.findById(SOCIO_ID)).thenReturn(Optional.of(socio()));
        when(planRepositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.contratar(SOCIO_ID, new ContratarSolicitud(99L, "DEBITO")));
        verify(pagoRepositorio, never()).save(any());
    }

    // ---------- reservas ----------

    private void prepararReserva(LocalDate fecha, Clase clase, List<Membresia> membresias) {
        when(socioRepositorio.findById(SOCIO_ID)).thenReturn(Optional.of(socio()));
        when(claseRepositorio.findById(5L)).thenReturn(Optional.of(clase));
        when(membresiaRepositorio.findBySocioIdOrderByFechaInicioDesc(SOCIO_ID)).thenReturn(membresias);
    }

    private List<Membresia> membresiaFullVigente() {
        return List.of(membresia(plan(2L, 29990, 1, true), hoy.minusDays(5), hoy.plusDays(25), "ACTIVA"));
    }

    @Test
    @DisplayName("reservar: con membresía, día correcto y cupo crea la reserva CONFIRMADA")
    void reservar_valida_creaReserva() {
        LocalDate fecha = hoy.plusDays(3);
        prepararReserva(fecha, clase(diaDe(fecha), 10), membresiaFullVigente());
        when(reservaRepositorio.existsBySocioIdAndClaseIdAndFechaAndEstado(SOCIO_ID, 5L, fecha, "CONFIRMADA")).thenReturn(false);
        when(reservaRepositorio.countByClaseIdAndFechaAndEstado(5L, fecha, "CONFIRMADA")).thenReturn(3L);
        when(reservaRepositorio.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        Reserva r = servicio.reservar(SOCIO_ID, new ReservarSolicitud(5L, fecha));

        assertEquals("CONFIRMADA", r.getEstado());
        assertEquals(fecha, r.getFecha());
    }

    @Test
    @DisplayName("reservar: no permite fechas pasadas")
    void reservar_fechaPasada_lanzaExcepcion() {
        LocalDate fecha = hoy.minusDays(1);
        when(socioRepositorio.findById(SOCIO_ID)).thenReturn(Optional.of(socio()));
        when(claseRepositorio.findById(5L)).thenReturn(Optional.of(clase(diaDe(fecha), 10)));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> servicio.reservar(SOCIO_ID, new ReservarSolicitud(5L, fecha)));
        assertTrue(ex.getMessage().contains("pasada"));
    }

    @Test
    @DisplayName("reservar: no permite más de 30 días de anticipación")
    void reservar_muyAnticipada_lanzaExcepcion() {
        LocalDate fecha = hoy.plusDays(PortalServicio.DIAS_MAXIMOS_ANTICIPACION + 1);
        when(socioRepositorio.findById(SOCIO_ID)).thenReturn(Optional.of(socio()));
        when(claseRepositorio.findById(5L)).thenReturn(Optional.of(clase(diaDe(fecha), 10)));

        assertThrows(ReglaNegocioException.class, () -> servicio.reservar(SOCIO_ID, new ReservarSolicitud(5L, fecha)));
    }

    @Test
    @DisplayName("reservar: la fecha debe coincidir con el día de la clase")
    void reservar_diaIncorrecto_lanzaExcepcion() {
        LocalDate fecha = hoy.plusDays(3);
        String otroDia = diaDe(fecha.plusDays(1));
        when(socioRepositorio.findById(SOCIO_ID)).thenReturn(Optional.of(socio()));
        when(claseRepositorio.findById(5L)).thenReturn(Optional.of(clase(otroDia, 10)));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> servicio.reservar(SOCIO_ID, new ReservarSolicitud(5L, fecha)));
        assertTrue(ex.getMessage().contains(otroDia.toLowerCase()));
    }

    @Test
    @DisplayName("reservar: sin membresía activa para esa fecha no puede reservar")
    void reservar_sinMembresia_lanzaExcepcion() {
        LocalDate fecha = hoy.plusDays(3);
        prepararReserva(fecha, clase(diaDe(fecha), 10), List.of());

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> servicio.reservar(SOCIO_ID, new ReservarSolicitud(5L, fecha)));
        assertTrue(ex.getMessage().contains("membresía activa"));
    }

    @Test
    @DisplayName("reservar: el plan Básico no incluye clases grupales")
    void reservar_planSinClases_lanzaExcepcion() {
        LocalDate fecha = hoy.plusDays(3);
        prepararReserva(fecha, clase(diaDe(fecha), 10),
                List.of(membresia(plan(1L, 19990, 1, false), hoy.minusDays(5), hoy.plusDays(25), "ACTIVA")));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> servicio.reservar(SOCIO_ID, new ReservarSolicitud(5L, fecha)));
        assertEquals("Tu plan no incluye clases grupales", ex.getMessage());
    }

    @Test
    @DisplayName("reservar: no permite reservar dos veces la misma clase el mismo día")
    void reservar_duplicada_lanzaConflicto() {
        LocalDate fecha = hoy.plusDays(3);
        prepararReserva(fecha, clase(diaDe(fecha), 10), membresiaFullVigente());
        when(reservaRepositorio.existsBySocioIdAndClaseIdAndFechaAndEstado(SOCIO_ID, 5L, fecha, "CONFIRMADA")).thenReturn(true);

        assertThrows(ConflictoException.class, () -> servicio.reservar(SOCIO_ID, new ReservarSolicitud(5L, fecha)));
        verify(reservaRepositorio, never()).save(any());
    }

    @Test
    @DisplayName("reservar: sin cupos disponibles no puede reservar")
    void reservar_sinCupo_lanzaExcepcion() {
        LocalDate fecha = hoy.plusDays(3);
        prepararReserva(fecha, clase(diaDe(fecha), 10), membresiaFullVigente());
        when(reservaRepositorio.existsBySocioIdAndClaseIdAndFechaAndEstado(SOCIO_ID, 5L, fecha, "CONFIRMADA")).thenReturn(false);
        when(reservaRepositorio.countByClaseIdAndFechaAndEstado(5L, fecha, "CONFIRMADA")).thenReturn(10L);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> servicio.reservar(SOCIO_ID, new ReservarSolicitud(5L, fecha)));
        assertTrue(ex.getMessage().contains("cupos"));
    }

    @Test
    @DisplayName("cuposDisponibles: resta las reservas confirmadas al cupo máximo")
    void cuposDisponibles_restaConfirmadas() {
        LocalDate fecha = hoy.plusDays(3);
        when(claseRepositorio.findById(5L)).thenReturn(Optional.of(clase(diaDe(fecha), 10)));
        when(reservaRepositorio.countByClaseIdAndFechaAndEstado(5L, fecha, "CONFIRMADA")).thenReturn(4L);

        assertEquals(6L, servicio.cuposDisponibles(5L, fecha));
    }

    @Test
    @DisplayName("cancelarReserva: cambia el estado a CANCELADA")
    void cancelar_propia_laCancela() {
        when(reservaRepositorio.findById(9L)).thenReturn(Optional.of(reserva(SOCIO_ID, hoy.plusDays(2), "CONFIRMADA")));
        when(reservaRepositorio.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals("CANCELADA", servicio.cancelarReserva(SOCIO_ID, 9L).getEstado());
    }

    @Test
    @DisplayName("cancelarReserva: no permite cancelar la reserva de otro socio")
    void cancelar_ajena_lanzaExcepcion() {
        when(reservaRepositorio.findById(9L)).thenReturn(Optional.of(reserva(2L, hoy.plusDays(2), "CONFIRMADA")));

        assertThrows(NoAutorizadoException.class, () -> servicio.cancelarReserva(SOCIO_ID, 9L));
        verify(reservaRepositorio, never()).save(any());
    }

    @Test
    @DisplayName("cancelarReserva: no permite cancelar reservas pasadas")
    void cancelar_pasada_lanzaExcepcion() {
        when(reservaRepositorio.findById(9L)).thenReturn(Optional.of(reserva(SOCIO_ID, hoy.minusDays(1), "CONFIRMADA")));

        assertThrows(ReglaNegocioException.class, () -> servicio.cancelarReserva(SOCIO_ID, 9L));
    }

    // ---------- perfil ----------

    @Test
    @DisplayName("actualizarPerfil: al cambiar el email también cambia el usuario de login")
    void actualizarPerfil_nuevoEmail_actualizaUsuario() {
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario("ana@mail.cl");
        when(socioRepositorio.findById(SOCIO_ID)).thenReturn(Optional.of(socio()));
        when(socioRepositorio.existsByEmail("ana.nueva@mail.cl")).thenReturn(false);
        when(usuarioRepositorio.existsByNombreUsuario("ana.nueva@mail.cl")).thenReturn(false);
        when(usuarioRepositorio.findBySocioId(SOCIO_ID)).thenReturn(Optional.of(usuario));
        when(socioRepositorio.save(any(Socio.class))).thenAnswer(inv -> inv.getArgument(0));

        Socio actualizado = servicio.actualizarPerfil(SOCIO_ID, new PerfilSolicitud("Ana.Nueva@mail.cl", "+56900000000"));

        assertEquals("ana.nueva@mail.cl", actualizado.getEmail());
        assertEquals("ana.nueva@mail.cl", usuario.getNombreUsuario());
        verify(usuarioRepositorio).save(usuario);
    }

    @Test
    @DisplayName("cambiarPassword: rechaza si la contraseña actual es incorrecta")
    void cambiarPassword_actualIncorrecta_lanzaExcepcion() {
        Usuario usuario = new Usuario();
        usuario.setPassword("$2a$actual");
        when(usuarioRepositorio.findBySocioId(SOCIO_ID)).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("mala", "$2a$actual")).thenReturn(false);

        assertThrows(ReglaNegocioException.class,
                () -> servicio.cambiarPassword(SOCIO_ID, new CambioPasswordSolicitud("mala", "nueva123")));
        verify(usuarioRepositorio, never()).save(any());
    }

    @Test
    @DisplayName("cambiarPassword: con la contraseña actual correcta guarda la nueva encriptada")
    void cambiarPassword_correcta_guardaNueva() {
        Usuario usuario = new Usuario();
        usuario.setPassword("$2a$actual");
        when(usuarioRepositorio.findBySocioId(SOCIO_ID)).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("cliente123", "$2a$actual")).thenReturn(true);
        when(passwordEncoder.encode("nueva123")).thenReturn("$2a$nueva");

        servicio.cambiarPassword(SOCIO_ID, new CambioPasswordSolicitud("cliente123", "nueva123"));

        assertEquals("$2a$nueva", usuario.getPassword());
        verify(usuarioRepositorio).save(usuario);
    }

    // ---------- carrito ----------

    @Test
    @DisplayName("comprar: crea el pedido con sus detalles y encadena una membresía por unidad")
    void comprar_carrito_encadenaMembresiasYSumaTotal() {
        Plan full = plan(2L, 29990, 1, true);
        Plan anual = plan(3L, 24990, 12, true);
        when(socioRepositorio.findById(SOCIO_ID)).thenReturn(Optional.of(socio()));
        when(membresiaRepositorio.findBySocioIdOrderByFechaInicioDesc(SOCIO_ID)).thenReturn(List.of());
        when(planRepositorio.findById(2L)).thenReturn(Optional.of(full));
        when(planRepositorio.findById(3L)).thenReturn(Optional.of(anual));
        List<Membresia> creadas = new java.util.ArrayList<>();
        when(membresiaRepositorio.save(any(Membresia.class))).thenAnswer(inv -> {
            creadas.add(inv.getArgument(0));
            return inv.getArgument(0);
        });
        when(pagoRepositorio.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));
        when(pedidoRepositorio.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        Pedido pedido = servicio.comprar(SOCIO_ID, new CompraSolicitud(
                List.of(new ItemCarrito(2L, 2), new ItemCarrito(3L, 1)), "CREDITO"));

        assertEquals("PAGADO", pedido.getEstado());
        assertEquals(2, pedido.getDetalles().size());
        assertEquals(29990 * 2 + 24990 * 12, pedido.getTotal().intValue());
        assertSame(pedido, pedido.getDetalles().get(0).getPedido());
        // 2 meses de Full seguidos y luego el Anual
        assertEquals(3, creadas.size());
        assertEquals(hoy, creadas.get(0).getFechaInicio());
        assertEquals(creadas.get(0).getFechaFin().plusDays(1), creadas.get(1).getFechaInicio());
        assertEquals(creadas.get(1).getFechaFin().plusDays(1), creadas.get(2).getFechaInicio());
        verify(pagoRepositorio, times(3)).save(any(Pago.class));
    }

    @Test
    @DisplayName("comprar: si ya tiene membresía vigente, el carrito empieza cuando termine")
    void comprar_conVigente_empiezaDespues() {
        LocalDate finActual = hoy.plusDays(12);
        when(socioRepositorio.findById(SOCIO_ID)).thenReturn(Optional.of(socio()));
        when(membresiaRepositorio.findBySocioIdOrderByFechaInicioDesc(SOCIO_ID))
                .thenReturn(List.of(membresia(plan(2L, 29990, 1, true), hoy.minusDays(18), finActual, "ACTIVA")));
        when(planRepositorio.findById(2L)).thenReturn(Optional.of(plan(2L, 29990, 1, true)));
        when(membresiaRepositorio.save(any(Membresia.class))).thenAnswer(inv -> inv.getArgument(0));
        when(pagoRepositorio.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));
        when(pedidoRepositorio.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        servicio.comprar(SOCIO_ID, new CompraSolicitud(List.of(new ItemCarrito(2L, 1)), "DEBITO"));

        verify(membresiaRepositorio).save(org.mockito.ArgumentMatchers.argThat(m -> m.getFechaInicio().equals(finActual.plusDays(1))));
    }

    @Test
    @DisplayName("comprar: si un plan no existe no se guarda el pedido")
    void comprar_planInexistente_noGuardaPedido() {
        when(socioRepositorio.findById(SOCIO_ID)).thenReturn(Optional.of(socio()));
        when(membresiaRepositorio.findBySocioIdOrderByFechaInicioDesc(SOCIO_ID)).thenReturn(List.of());
        when(planRepositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.comprar(SOCIO_ID, new CompraSolicitud(List.of(new ItemCarrito(99L, 1)), "DEBITO")));
        verify(pedidoRepositorio, never()).save(any());
    }

    @Test
    @DisplayName("pedidos: devuelve los pedidos del socio")
    void pedidos_delSocio() {
        when(socioRepositorio.findById(SOCIO_ID)).thenReturn(Optional.of(socio()));
        when(pedidoRepositorio.findBySocioIdOrderByIdDesc(SOCIO_ID)).thenReturn(List.of(new Pedido(), new Pedido()));

        assertEquals(2, servicio.pedidos(SOCIO_ID).size());
    }
}
