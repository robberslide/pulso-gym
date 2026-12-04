# Pulso Gym — Evaluación final Desarrollo Full Stack

Sistema de gestión para un gimnasio. **Backend:** Spring Boot 3 + JPA + H2. **Frontend:** React 18 (Vite) + Bootstrap 5 con un tema visual propio (oscuro, acento lima).

## Inicio de sesión

| Usuario | Contraseña | Rol | Puede |
|---------|-----------|-----|-------|
| `admin` | `admin123` | ADMIN | Todo, incluido eliminar y gestionar usuarios |
| `recepcion` | `recep123` | RECEPCION | Ver, crear y editar (no eliminar, no ve Usuarios) |
| `ana.rojas@mail.cl` | `cliente123` | CLIENTE | Portal del cliente (ver abajo) |

- Admin y recepción entran al panel; el cliente entra a su portal (`/portal`). Cada rol queda bloqueado fuera de su sección.
- `POST /api/auth/login` con `{"nombreUsuario":"admin","password":"admin123"}` devuelve `{id, nombreUsuario, nombre, rol}` o 401.
- Las contraseñas se guardan encriptadas con BCrypt y nunca se devuelven en el JSON.
- La sesión se guarda en el navegador (localStorage) y las rutas del frontend están protegidas según el rol.
- Es un login simple: los permisos se aplican en el frontend; la API no exige token.

## Portal del cliente

Cualquier persona puede crear su cuenta desde **"Crea tu cuenta"** en el login (`POST /api/auth/registro`): se crea el Socio y su Usuario con rol CLIENTE. El email es su usuario.

| Sección | Qué hace | Endpoint |
|---|---|---|
| Inicio | Plan vigente, días restantes, renovación programada y próximas clases | `GET /api/portal/{socioId}/membresias`, `/reservas`, `/asistencias` |
| Planes | Agregar uno o varios planes al carrito (con cantidad) | — |
| Carrito | Cambiar cantidades, quitar, ver cómo quedarán las fechas y pagar todo junto (pago simulado) | `POST /api/portal/{socioId}/pedidos` |
| Clases | Horario semanal, reservar con cupos en tiempo real y cancelar | `POST /api/portal/{socioId}/reservas`, `PUT …/reservas/{id}/cancelar`, `GET /api/portal/clases/{id}/cupos?fecha=` |
| Historial | Pedidos, membresías, pagos, reservas y asistencias | `GET /api/portal/{socioId}/pedidos`, `/pagos`, etc. |
| Mi perfil | Cambiar email, teléfono y contraseña | `PUT /api/portal/{socioId}/perfil`, `/password` |

**Carrito y pedidos:**
- El carrito se guarda en el navegador (por cliente), así no se pierde al recargar. Máximo 12 unidades por plan.
- Al pagar se crea un **Pedido** con un **DetallePedido** por plan. Por cada unidad se crea una membresía y su pago, encadenadas una después de otra.
- El administrador ve los pedidos en el panel (**Pedidos**), puede cambiar su estado (Pagado/Anulado) y su método de pago, o eliminarlos. Los pedidos solo se crean desde el carrito.

**Reglas de negocio (en `PortalServicio`):**
- Si el cliente tiene una membresía vigente, lo que compra empieza el día siguiente a que termine (renovación). El monto es precio mensual × meses.
- Para reservar: fecha no pasada y hasta 30 días adelante, el día debe coincidir con el de la clase, membresía activa en esa fecha, plan con clases grupales (el Básico no incluye), sin reserva duplicada y con cupo.
- Solo se pueden cancelar reservas propias, confirmadas y futuras.

## Cumple con el alcance mínimo

| # | Entidad | Endpoint | Relaciones |
|---|---------|----------|------------|
| 1 | Plan | `/api/planes` | — |
| 2 | Socio | `/api/socios` | — |
| 3 | Entrenador | `/api/entrenadores` | — |
| 4 | Membresia | `/api/membresias` | Socio, Plan |
| 5 | Clase | `/api/clases` | Entrenador |
| 6 | Reserva | `/api/reservas` | Socio, Clase |
| 7 | Pago | `/api/pagos` | Membresia |
| 8 | Asistencia | `/api/asistencias` | Socio, Clase |
| 9 | Usuario | `/api/usuarios` | Socio (solo clientes) |
| 10 | Pedido | `/api/pedidos` (GET, PUT, DELETE) | Socio, DetallePedido |
| 11 | DetallePedido | dentro de Pedido | Pedido, Plan |

Cada endpoint tiene el CRUD completo:

| Operación | Método | Ruta | Respuesta |
|-----------|--------|------|-----------|
| Listar | GET | `/api/{recurso}` | 200 |
| Buscar por id | GET | `/api/{recurso}/{id}` | 200 / 404 |
| Crear | POST | `/api/{recurso}` | 201 / 400 |
| Actualizar | PUT | `/api/{recurso}/{id}` | 200 / 400 / 404 |
| Eliminar | DELETE | `/api/{recurso}/{id}` | 204 / 404 / 409 |

Para las relaciones se envía solo el id, por ejemplo al crear una membresía:

```json
{ "socio": { "id": 1 }, "plan": { "id": 2 }, "fechaInicio": "2026-12-01", "fechaFin": "2026-12-31", "estado": "ACTIVA" }
```

## Cómo ejecutarlo

Requisitos: **Java 17+**, **Maven** (o IntelliJ / VS Code con Spring Boot) y **Node 18+**.

### 1. Backend
```bash
cd backend
mvn spring-boot:run
```
- API en http://localhost:8080/api
- Al iniciar se cargan datos de ejemplo (clase `DatosIniciales`).
- Consola H2 en http://localhost:8080/h2-console → JDBC URL `jdbc:h2:mem:pulsogym`, usuario `sa`, sin contraseña.
- H2 es en memoria: los datos se reinician cada vez que se detiene la app.

### 2. Frontend (otra terminal)
```bash
cd frontend
npm install
npm run dev
```
- App en http://localhost:5173
- Si la API está en otra URL, copia `.env.example` a `.env` y cambia `VITE_API_URL`.

## Estructura

```
backend/src/main/java/cl/duoc/pulsogym/
├── modelo/          # 8 entidades JPA con validaciones (@NotBlank, @Email, @Min…)
├── repositorio/     # Interfaces JpaRepository
├── servicio/        # Lógica de negocio (listar, buscarPorId, crear, actualizar, eliminar)
├── controlador/     # @RestController con los endpoints REST
├── excepcion/       # Excepciones propias + manejador global (respuestas JSON)
└── config/          # CORS para React y carga de datos de ejemplo

frontend/src/
├── api/cliente.js           # Instancia de Axios
├── servicios/               # Un servicio por entidad (listar, obtener, crear, actualizar, eliminar)
├── componentes/             # PaginaCrud (tabla + modal), formularios, notificaciones, menú
├── paginas/                 # Inicio (dashboard) + una página por entidad
├── utils/formato.js         # Formato de pesos chilenos, fechas y horas
└── estilos/tema.css         # Identidad visual propia sobre Bootstrap
```

## Pruebas unitarias

### Backend (JUnit 5 + Mockito + MockMvc) — 131 pruebas
```bash
cd backend
mvn test
```
- `servicio/*ServicioTest` (8 clases): listar, buscar (existe / no existe), crear (id nulo, relaciones resueltas desde la BD, relación inexistente), actualizar (existe / no existe) y eliminar (existe / no existe / con registros asociados → 409). El repositorio es un mock: no se usa la BD.
- `servicio/UsuarioServicioTest`: encriptación de contraseña, mantenerla al editar, no borrar al único admin y login (correcto, incorrecto, inexistente, desactivado).
- `servicio/PortalServicioTest`: registro, compra del carrito (pedido, total y membresías encadenadas), contratar/renovar, todas las reglas de reserva, cupos, cancelación, perfil y contraseña.
- `servicio/PedidoServicioTest`: listar, buscar, cambiar estado y eliminar pedidos.
- `controlador/AuthControladorTest`: login 200, 401 y 400.
- `controlador/SocioControladorTest`: códigos HTTP 200, 201, 204, 400 (validaciones), 404 y 409 con MockMvc, sin levantar Spring.

### Frontend (Vitest + Testing Library) — 69 pruebas
```bash
cd frontend
npm run test:run     # una vez
npm test             # modo observador
```
- `PaginaCrud.test.jsx`: leer, buscar, validar, crear, actualizar y eliminar desde la interfaz, con servicios simulados; recepción no ve el botón eliminar.
- `Login.test.jsx`: login correcto/incorrecto, rutas protegidas y acceso por rol (admin, recepción, cliente).
- `Registro.test.jsx` y `Portal.test.jsx`: registro, agregar al carrito, cantidades, quitar, pagar el carrito, reservar con cupos, cancelar e inicio del cliente.
- `fechas.test.js`: cálculo de próximas fechas de clase y membresía vigente.
- `crearServicio.test.js`: cada operación llama al método HTTP y a la URL correctos.
- `formato`, `cliente` e `Insignia`: funciones de apoyo y componentes.

## Manejo de errores
- **400:** campos inválidos. El frontend muestra el mensaje debajo de cada input.
- **404:** el registro no existe.
- **409:** RUT o email repetido, o se intenta eliminar un registro que otro usa (ej. un socio con membresías).
