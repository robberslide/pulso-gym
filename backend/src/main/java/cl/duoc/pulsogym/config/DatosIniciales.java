package cl.duoc.pulsogym.config;

import cl.duoc.pulsogym.modelo.*;
import cl.duoc.pulsogym.repositorio.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalTime;

// Carga datos de ejemplo al iniciar la app para que el frontend no parta vacío
@Configuration
public class DatosIniciales {

    @Bean
    CommandLineRunner cargarDatos(PlanRepositorio planes, SocioRepositorio socios,
                                  EntrenadorRepositorio entrenadores, MembresiaRepositorio membresias,
                                  ClaseRepositorio clases, ReservaRepositorio reservas,
                                  PagoRepositorio pagos, AsistenciaRepositorio asistencias,
                                  UsuarioRepositorio usuarios, PedidoRepositorio pedidos,
                                  PasswordEncoder encoder) {
        return args -> {
            // Usuarios para iniciar sesión (contraseñas encriptadas con BCrypt)
            usuarios.save(usuario("admin", "Administrador", encoder.encode("admin123"), "ADMIN"));
            usuarios.save(usuario("recepcion", "Recepción", encoder.encode("recep123"), "RECEPCION"));

            Plan basico = planes.save(plan("Básico", "Acceso a sala de máquinas", 19990, 1, false));
            Plan full = planes.save(plan("Full", "Máquinas + clases grupales ilimitadas", 29990, 1, true));
            Plan anual = planes.save(plan("Anual Full", "Plan Full por 12 meses con precio rebajado", 24990, 12, true));

            Socio ana = socios.save(socio("12.345.678-5", "Ana", "Rojas", "ana.rojas@mail.cl", "+56911112222", LocalDate.of(1998, 4, 12)));
            Socio diego = socios.save(socio("19.876.543-2", "Diego", "Muñoz", "diego.munoz@mail.cl", "+56933334444", LocalDate.of(2001, 9, 3)));
            Socio camila = socios.save(socio("20.111.222-3", "Camila", "Soto", "camila.soto@mail.cl", "+56955556666", LocalDate.of(2003, 1, 25)));

            Entrenador pedro = entrenadores.save(entrenador("Pedro", "González", "Musculación", "pedro@pulsogym.cl", "+56977778888"));
            Entrenador valeria = entrenadores.save(entrenador("Valeria", "Díaz", "Funcional y HIIT", "valeria@pulsogym.cl", "+56999990000"));

            Membresia m1 = membresias.save(membresia(ana, full, LocalDate.now().minusDays(10), LocalDate.now().plusDays(20), "ACTIVA"));
            Membresia m2 = membresias.save(membresia(diego, anual, LocalDate.now().minusMonths(2), LocalDate.now().plusMonths(10), "ACTIVA"));
            membresias.save(membresia(camila, basico, LocalDate.now().minusMonths(2), LocalDate.now().minusMonths(1), "VENCIDA"));

            Clase spinning = clases.save(clase("Spinning", "Cardio en bicicleta estática", "LUNES", LocalTime.of(19, 0), 20, valeria));
            Clase hiit = clases.save(clase("HIIT", "Intervalos de alta intensidad", "MIERCOLES", LocalTime.of(8, 30), 15, valeria));
            Clase fuerza = clases.save(clase("Fuerza 101", "Técnica básica de levantamiento", "VIERNES", LocalTime.of(18, 0), 10, pedro));

            // Cliente de ejemplo para el portal: Ana inicia sesión con su email
            Usuario clienteAna = usuario("ana.rojas@mail.cl", "Ana Rojas", encoder.encode("cliente123"), "CLIENTE");
            clienteAna.setSocio(ana);
            usuarios.save(clienteAna);

            reservas.save(reserva(ana, spinning, LocalDate.now().plusDays(2), "CONFIRMADA"));
            reservas.save(reserva(diego, fuerza, LocalDate.now().plusDays(4), "CONFIRMADA"));
            reservas.save(reserva(ana, hiit, LocalDate.now().plusDays(1), "CANCELADA"));

            pagos.save(pago(m1, 29990, LocalDate.now().minusDays(10), "DEBITO"));

            // Pedido de ejemplo: Ana compró su plan Full desde el carrito
            Pedido pedidoAna = new Pedido();
            pedidoAna.setSocio(ana);
            pedidoAna.setFecha(LocalDate.now().minusDays(10));
            pedidoAna.setMetodoPago("DEBITO");
            pedidoAna.setEstado("PAGADO");
            pedidoAna.agregarDetalle(new DetallePedido(full, 1));
            pedidoAna.setTotal(29990);
            pedidos.save(pedidoAna);
            pagos.save(pago(m2, 299880, LocalDate.now().minusMonths(2), "TRANSFERENCIA"));

            asistencias.save(asistencia(ana, spinning, LocalDate.now().minusDays(5), LocalTime.of(18, 55)));
            asistencias.save(asistencia(diego, fuerza, LocalDate.now().minusDays(3), LocalTime.of(17, 50)));
        };
    }

    private Usuario usuario(String nombreUsuario, String nombre, String passwordEncriptada, String rol) {
        Usuario u = new Usuario();
        u.setNombreUsuario(nombreUsuario);
        u.setNombre(nombre);
        u.setPassword(passwordEncriptada);
        u.setRol(rol);
        u.setActivo(true);
        return u;
    }

    private Plan plan(String nombre, String descripcion, int precio, int meses, boolean incluyeClases) {
        Plan p = new Plan();
        p.setNombre(nombre);
        p.setDescripcion(descripcion);
        p.setPrecioMensual(precio);
        p.setDuracionMeses(meses);
        p.setIncluyeClases(incluyeClases);
        return p;
    }

    private Socio socio(String rut, String nombre, String apellido, String email, String telefono, LocalDate nacimiento) {
        Socio s = new Socio();
        s.setRut(rut);
        s.setNombre(nombre);
        s.setApellido(apellido);
        s.setEmail(email);
        s.setTelefono(telefono);
        s.setFechaNacimiento(nacimiento);
        return s;
    }

    private Entrenador entrenador(String nombre, String apellido, String especialidad, String email, String telefono) {
        Entrenador e = new Entrenador();
        e.setNombre(nombre);
        e.setApellido(apellido);
        e.setEspecialidad(especialidad);
        e.setEmail(email);
        e.setTelefono(telefono);
        return e;
    }

    private Membresia membresia(Socio socio, Plan plan, LocalDate inicio, LocalDate fin, String estado) {
        Membresia m = new Membresia();
        m.setSocio(socio);
        m.setPlan(plan);
        m.setFechaInicio(inicio);
        m.setFechaFin(fin);
        m.setEstado(estado);
        return m;
    }

    private Clase clase(String nombre, String descripcion, String dia, LocalTime hora, int cupo, Entrenador entrenador) {
        Clase c = new Clase();
        c.setNombre(nombre);
        c.setDescripcion(descripcion);
        c.setDiaSemana(dia);
        c.setHoraInicio(hora);
        c.setCupoMaximo(cupo);
        c.setEntrenador(entrenador);
        return c;
    }

    private Reserva reserva(Socio socio, Clase clase, LocalDate fecha, String estado) {
        Reserva r = new Reserva();
        r.setSocio(socio);
        r.setClase(clase);
        r.setFecha(fecha);
        r.setEstado(estado);
        return r;
    }

    private Pago pago(Membresia membresia, int monto, LocalDate fecha, String metodo) {
        Pago p = new Pago();
        p.setMembresia(membresia);
        p.setMonto(monto);
        p.setFechaPago(fecha);
        p.setMetodoPago(metodo);
        return p;
    }

    private Asistencia asistencia(Socio socio, Clase clase, LocalDate fecha, LocalTime hora) {
        Asistencia a = new Asistencia();
        a.setSocio(socio);
        a.setClase(clase);
        a.setFecha(fecha);
        a.setHoraEntrada(hora);
        return a;
    }
}
