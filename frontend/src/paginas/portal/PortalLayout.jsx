import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useSesion } from '../../contexto/Sesion.jsx'
import { ProveedorCarrito, useCarrito } from '../../contexto/Carrito.jsx'

const MENU = [
  { ruta: '/portal', texto: 'Inicio', icono: 'bi-house-door-fill', fin: true },
  { ruta: '/portal/planes', texto: 'Planes', icono: 'bi-tags-fill' },
  { ruta: '/portal/clases', texto: 'Clases', icono: 'bi-calendar-week-fill' },
  { ruta: '/portal/historial', texto: 'Historial', icono: 'bi-clock-history' },
  { ruta: '/portal/perfil', texto: 'Mi perfil', icono: 'bi-person-circle' },
]

// Estructura del portal del cliente: barra superior + contenido
export default function PortalLayout() {
  const { usuario } = useSesion()
  return (
    <ProveedorCarrito socioId={usuario.socioId}>
      <EstructuraPortal />
    </ProveedorCarrito>
  )
}

function EstructuraPortal() {
  const { usuario, cerrarSesion } = useSesion()
  const { totalUnidades } = useCarrito()
  const navegar = useNavigate()

  const salir = () => {
    cerrarSesion()
    navegar('/login', { replace: true })
  }

  return (
    <div className="portal">
      <header className="portal-barra">
        <div className="portal-barra-interior">
          <div className="marca">
            <i className="bi bi-heart-pulse-fill marca-acento me-2" />PULSO<span className="marca-acento">GYM</span>
          </div>
          <nav className="portal-nav">
            {MENU.map((m) => (
              <NavLink key={m.ruta} to={m.ruta} end={m.fin} className="portal-enlace">
                <i className={`bi ${m.icono}`} /> <span>{m.texto}</span>
              </NavLink>
            ))}
          </nav>
          <div className="d-flex align-items-center gap-2">
            <NavLink to="/portal/carrito" className="boton-carrito" title="Carrito" aria-label={`Carrito (${totalUnidades})`}>
              <i className="bi bi-cart3" />
              {totalUnidades > 0 && <span className="contador-carrito">{totalUnidades}</span>}
            </NavLink>
            <div className="avatar">{usuario?.nombre?.charAt(0)}</div>
            <button className="btn btn-icono" title="Cerrar sesión" onClick={salir}>
              <i className="bi bi-box-arrow-right" />
            </button>
          </div>
        </div>
      </header>
      <main className="portal-contenido">
        <Outlet />
      </main>
    </div>
  )
}
