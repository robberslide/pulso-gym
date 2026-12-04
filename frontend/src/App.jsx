import { Routes, Route, Navigate } from 'react-router-dom'
import BarraLateral from './componentes/BarraLateral.jsx'
import { ProveedorNotificaciones } from './componentes/Notificaciones.jsx'
import { ProveedorSesion } from './contexto/Sesion.jsx'
import RutaProtegida from './componentes/RutaProtegida.jsx'
import Login from './paginas/Login.jsx'
import Usuarios from './paginas/Usuarios.jsx'
import Registro from './paginas/Registro.jsx'
import PortalLayout from './paginas/portal/PortalLayout.jsx'
import PortalInicio from './paginas/portal/PortalInicio.jsx'
import PortalPlanes from './paginas/portal/PortalPlanes.jsx'
import PortalClases from './paginas/portal/PortalClases.jsx'
import PortalHistorial from './paginas/portal/PortalHistorial.jsx'
import PortalPerfil from './paginas/portal/PortalPerfil.jsx'
import PortalCarrito from './paginas/portal/PortalCarrito.jsx'
import Pedidos from './paginas/Pedidos.jsx'
import Inicio from './paginas/Inicio.jsx'
import Planes from './paginas/Planes.jsx'
import Socios from './paginas/Socios.jsx'
import Entrenadores from './paginas/Entrenadores.jsx'
import Membresias from './paginas/Membresias.jsx'
import Clases from './paginas/Clases.jsx'
import Reservas from './paginas/Reservas.jsx'
import Pagos from './paginas/Pagos.jsx'
import Asistencias from './paginas/Asistencias.jsx'

// Estructura con menú lateral: solo se muestra con sesión iniciada
function Panel() {
  return (
    <div className="app-layout">
      <BarraLateral />
      <main className="contenido">
        <Routes>
          <Route path="/" element={<Inicio />} />
          <Route path="/planes" element={<Planes />} />
          <Route path="/socios" element={<Socios />} />
          <Route path="/entrenadores" element={<Entrenadores />} />
          <Route path="/membresias" element={<Membresias />} />
          <Route path="/clases" element={<Clases />} />
          <Route path="/reservas" element={<Reservas />} />
          <Route path="/pagos" element={<Pagos />} />
          <Route path="/asistencias" element={<Asistencias />} />
          <Route path="/pedidos" element={<Pedidos />} />
          <Route path="/usuarios" element={<RutaProtegida soloAdmin><Usuarios /></RutaProtegida>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </div>
  )
}

export default function App() {
  return (
    <ProveedorSesion>
      <ProveedorNotificaciones>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/registro" element={<Registro />} />

          {/* Portal del cliente */}
          <Route path="/portal" element={<RutaProtegida roles={['CLIENTE']}><PortalLayout /></RutaProtegida>}>
            <Route index element={<PortalInicio />} />
            <Route path="planes" element={<PortalPlanes />} />
            <Route path="clases" element={<PortalClases />} />
            <Route path="historial" element={<PortalHistorial />} />
            <Route path="perfil" element={<PortalPerfil />} />
            <Route path="carrito" element={<PortalCarrito />} />
          </Route>

          {/* Panel de administración (admin y recepción) */}
          <Route path="/*" element={<RutaProtegida roles={['ADMIN', 'RECEPCION']}><Panel /></RutaProtegida>} />
        </Routes>
      </ProveedorNotificaciones>
    </ProveedorSesion>
  )
}
