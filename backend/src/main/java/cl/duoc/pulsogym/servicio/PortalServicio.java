package cl.duoc.pulsogym.servicio;

import cl.duoc.pulsogym.dto.*;
import cl.duoc.pulsogym.excepcion.ConflictoException;
import cl.duoc.pulsogym.excepcion.NoAutorizadoException;
import cl.duoc.pulsogym.excepcion.RecursoNoEncontradoException;
import cl.duoc.pulsogym.excepcion.ReglaNegocioException;
import cl.duoc.pulsogym.modelo.*;
import cl.duoc.pulsogym.repositorio.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

// Lógica del portal del cliente: registro, contratar planes, reservas, historial y perfil
@Service
public class PortalServicio {

    static final int DIAS_MAXIMOS_ANTICIPACION = 30;

    private static final Map<DayOfWeek, String> DIAS = Map.of(
            DayOfWeek.MONDAY, "LUNES", DayOfWeek.TUESDAY, "MARTES", DayOfWeek.WEDNESDAY, "MIERCOLES",
            DayOfWeek.THURSDAY, "JUEVES", DayOfWeek.FRIDAY, "VIERNES", DayOfWeek.SATURDAY, "SABADO",
            DayOfWeek.SUNDAY, "DOMINGO");

    private final SocioRepositorio socioRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final PlanRepositorio planRepositorio;
    private final MembresiaRepositorio membresiaRepositorio;
    private final PagoRepositorio pagoRepositorio;
    private final ClaseRepositorio claseRepositorio;
    private final ReservaRepositorio reservaRepositorio;
    private final AsistenciaRepositorio asistenciaRepositorio;
    private final PedidoRepositorio pedidoRepositorio;
    private final PasswordEncoder passwordEncoder;

    public PortalServicio(SocioRepositorio socioRepositorio, UsuarioRepositorio usuarioRepositorio,
                          PlanRepositorio planRepositorio, MembresiaRepositorio membresiaRepositorio,
                          PagoRepositorio pagoRepositorio, ClaseRepositorio claseRepositorio,
                          ReservaRepositorio reservaRepositorio, AsistenciaRepositorio asistenciaRepositorio,
                          PedidoRepositorio pedidoRepositorio, PasswordEncoder passwordEncoder) {
        this.socioRepositorio = socioRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.planRepositorio = planRepositorio;
        this.membresiaRepositorio = membresiaRepositorio;
        this.pagoRepositorio = pagoRepositorio;
        this.claseRepositorio = claseRepositorio;
        this.reservaRepositorio = reservaRepositorio;
        this.asistenciaRepositorio = asistenciaRepositorio;
        this.pedidoRepositorio = pedidoRepositorio;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------- Registro ----------

    @Transactional
    public LoginRespuesta registrar(RegistroSolicitud datos) {
        String email = datos.email().trim().toLowerCase();
        if (socioRepositorio.existsByRut(datos.rut().trim())) {
            throw new ConflictoException("Ya existe un socio registrado con ese RUT");
        }
        if (socioRepositorio.existsByEmail(email) || usuarioRepositorio.existsByNombreUsuario(email)) {
            throw new ConflictoException("Ya existe una cuenta con ese email");
        }

        Socio socio = new Socio();
        socio.setRut(datos.rut().trim());
        socio.setNombre(datos.nombre().trim());
        socio.setApellido(datos.apellido().trim());
        socio.setEmail(email);
        socio.setTelefono(datos.telefono());
        socio.setFechaNacimiento(datos.fechaNacimiento());
        socio = socioRepositorio.save(socio);

        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(email);
        usuario.setNombre(socio.getNombre() + " " + socio.getApellido());
        usuario.setPassword(passwordEncoder.encode(datos.password()));
        usuario.setRol("CLIENTE");
        usuario.setActivo(true);
        usuario.setSocio(socio);
        return LoginRespuesta.desde(usuarioRepositorio.save(usuario));
    }

    // ---------- Perfil ----------

    public Socio perfil(Long socioId) {
        return socioRepositorio.findById(socioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Socio", socioId));
    }

    @Transactional
    public Socio actualizarPerfil(Long socioId, PerfilSolicitud datos) {
        Socio socio = perfil(socioId);
        String email = datos.email().trim().toLowerCase();
        if (!email.equalsIgnoreCase(socio.getEmail())) {
            if (socioRepositorio.existsByEmail(email) || usuarioRepositorio.existsByNombreUsuario(email)) {
                throw new ConflictoException("Ya existe una cuenta con ese email");
            }
            // El email también es el nombre de usuario para iniciar sesión
            usuarioRepositorio.findBySocioId(socioId).ifPresent(u -> {
                u.setNombreUsuario(email);
                usuarioRepositorio.save(u);
            });
        }
        socio.setEmail(email);
        socio.setTelefono(datos.telefono());
        return socioRepositorio.save(socio);
    }

    @Transactional
    public void cambiarPassword(Long socioId, CambioPasswordSolicitud datos) {
        Usuario usuario = usuarioRepositorio.findBySocioId(socioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario del socio", socioId));
        if (!passwordEncoder.matches(datos.actual(), usuario.getPassword())) {
            throw new ReglaNegocioException("La contraseña actual no es correcta");
        }
        usuario.setPassword(passwordEncoder.encode(datos.nueva()));
        usuarioRepositorio.save(usuario);
    }

    // ---------- Historial ----------

    public List<Membresia> membresias(Long socioId) {
        perfil(socioId);
        return membresiaRepositorio.findBySocioIdOrderByFechaInicioDesc(socioId);
    }

    public List<Pago> pagos(Long socioId) {
        perfil(socioId);
        return pagoRepositorio.findByMembresiaSocioIdOrderByFechaPagoDesc(socioId);
    }

    public List<Reserva> reservas(Long socioId) {
        perfil(socioId);
        return reservaRepositorio.findBySocioIdOrderByFechaDesc(socioId);
    }

    public List<Asistencia> asistencias(Long socioId) {
        perfil(socioId);
        return asistenciaRepositorio.findBySocioIdOrderByFechaDesc(socioId);
    }

    // ---------- Contratar / renovar ----------

    @Transactional
    public ContratacionRespuesta contratar(Long socioId, ContratarSolicitud datos) {
        Socio socio = perfil(socioId);
        Plan plan = buscarPlan(datos.planId());
        LocalDate hoy = LocalDate.now();
        LocalDate finVigente = finUltimaVigente(socioId, hoy);

        Membresia membresia = crearMembresia(socio, plan, finVigente != null ? finVigente.plusDays(1) : hoy);
        Pago pago = crearPago(membresia, datos.metodoPago(), hoy);
        return new ContratacionRespuesta(membresia, pago, finVigente != null);
    }

    // ---------- Carrito / pedidos ----------

    /*
      Paga el carrito: crea un Pedido con un detalle por plan y, por cada unidad comprada,
      una membresía con su pago. Las membresías quedan encadenadas una después de otra.
    */
    @Transactional
    public Pedido comprar(Long socioId, CompraSolicitud datos) {
        Socio socio = perfil(socioId);
        LocalDate hoy = LocalDate.now();
        LocalDate ultimoFin = finUltimaVigente(socioId, hoy);

        Pedido pedido = new Pedido();
        pedido.setSocio(socio);
        pedido.setFecha(hoy);
        pedido.setMetodoPago(datos.metodoPago());
        pedido.setEstado("PAGADO");

        int total = 0;
        for (ItemCarrito item : datos.items()) {
            Plan plan = buscarPlan(item.planId());
            DetallePedido detalle = new DetallePedido(plan, item.cantidad());
            pedido.agregarDetalle(detalle);
            total += detalle.getSubtotal();

            for (int i = 0; i < item.cantidad(); i++) {
                LocalDate inicio = ultimoFin != null ? ultimoFin.plusDays(1) : hoy;
                Membresia membresia = crearMembresia(socio, plan, inicio);
                crearPago(membresia, datos.metodoPago(), hoy);
                ultimoFin = membresia.getFechaFin();
            }
        }
        pedido.setTotal(total);
        return pedidoRepositorio.save(pedido);
    }

    public List<Pedido> pedidos(Long socioId) {
        perfil(socioId);
        return pedidoRepositorio.findBySocioIdOrderByIdDesc(socioId);
    }

    private Plan buscarPlan(Long planId) {
        return planRepositorio.findById(planId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Plan", planId));
    }

    // Fecha de término de la membresía activa más lejana (null si no tiene una vigente)
    private LocalDate finUltimaVigente(Long socioId, LocalDate hoy) {
        return membresiaRepositorio.findBySocioIdOrderByFechaInicioDesc(socioId).stream()
                .filter(m -> "ACTIVA".equals(m.getEstado()) && !m.getFechaFin().isBefore(hoy))
                .map(Membresia::getFechaFin)
                .max(Comparator.naturalOrder())
                .orElse(null);
    }

    private Membresia crearMembresia(Socio socio, Plan plan, LocalDate inicio) {
        Membresia membresia = new Membresia();
        membresia.setSocio(socio);
        membresia.setPlan(plan);
        membresia.setFechaInicio(inicio);
        membresia.setFechaFin(inicio.plusMonths(plan.getDuracionMeses()).minusDays(1));
        membresia.setEstado("ACTIVA");
        return membresiaRepositorio.save(membresia);
    }

    private Pago crearPago(Membresia membresia, String metodoPago, LocalDate fecha) {
        Plan plan = membresia.getPlan();
        Pago pago = new Pago();
        pago.setMembresia(membresia);
        pago.setMonto(plan.getPrecioMensual() * plan.getDuracionMeses());
        pago.setFechaPago(fecha);
        pago.setMetodoPago(metodoPago);
        return pagoRepositorio.save(pago);
    }

    // ---------- Reservas ----------

    public long cuposDisponibles(Long claseId, LocalDate fecha) {
        Clase clase = claseRepositorio.findById(claseId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Clase", claseId));
        long ocupados = reservaRepositorio.countByClaseIdAndFechaAndEstado(claseId, fecha, "CONFIRMADA");
        return Math.max(0, clase.getCupoMaximo() - ocupados);
    }

    @Transactional
    public Reserva reservar(Long socioId, ReservarSolicitud datos) {
        Socio socio = perfil(socioId);
        Clase clase = claseRepositorio.findById(datos.claseId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Clase", datos.claseId()));
        LocalDate fecha = datos.fecha();
        LocalDate hoy = LocalDate.now();

        if (fecha.isBefore(hoy)) {
            throw new ReglaNegocioException("No puedes reservar en una fecha pasada");
        }
        if (fecha.isAfter(hoy.plusDays(DIAS_MAXIMOS_ANTICIPACION))) {
            throw new ReglaNegocioException("Solo puedes reservar con hasta " + DIAS_MAXIMOS_ANTICIPACION + " días de anticipación");
        }
        if (!DIAS.get(fecha.getDayOfWeek()).equals(clase.getDiaSemana())) {
            throw new ReglaNegocioException("Esa clase se dicta los días " + clase.getDiaSemana().toLowerCase());
        }

        List<Membresia> vigentesEseDia = membresiaRepositorio.findBySocioIdOrderByFechaInicioDesc(socioId).stream()
                .filter(m -> "ACTIVA".equals(m.getEstado())
                        && !m.getFechaInicio().isAfter(fecha) && !m.getFechaFin().isBefore(fecha))
                .toList();
        if (vigentesEseDia.isEmpty()) {
            throw new ReglaNegocioException("Necesitas una membresía activa para esa fecha");
        }
        if (vigentesEseDia.stream().noneMatch(m -> Boolean.TRUE.equals(m.getPlan().getIncluyeClases()))) {
            throw new ReglaNegocioException("Tu plan no incluye clases grupales");
        }
        if (reservaRepositorio.existsBySocioIdAndClaseIdAndFechaAndEstado(socioId, clase.getId(), fecha, "CONFIRMADA")) {
            throw new ConflictoException("Ya tienes una reserva en esa clase para ese día");
        }
        if (reservaRepositorio.countByClaseIdAndFechaAndEstado(clase.getId(), fecha, "CONFIRMADA") >= clase.getCupoMaximo()) {
            throw new ReglaNegocioException("La clase no tiene cupos disponibles para esa fecha");
        }

        Reserva reserva = new Reserva();
        reserva.setSocio(socio);
        reserva.setClase(clase);
        reserva.setFecha(fecha);
        reserva.setEstado("CONFIRMADA");
        return reservaRepositorio.save(reserva);
    }

    @Transactional
    public Reserva cancelarReserva(Long socioId, Long reservaId) {
        Reserva reserva = reservaRepositorio.findById(reservaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva", reservaId));
        if (!reserva.getSocio().getId().equals(socioId)) {
            throw new NoAutorizadoException("Esa reserva no te pertenece");
        }
        if ("CANCELADA".equals(reserva.getEstado())) {
            throw new ReglaNegocioException("La reserva ya está cancelada");
        }
        if (reserva.getFecha().isBefore(LocalDate.now())) {
            throw new ReglaNegocioException("No puedes cancelar una reserva pasada");
        }
        reserva.setEstado("CANCELADA");
        return reservaRepositorio.save(reserva);
    }
}
