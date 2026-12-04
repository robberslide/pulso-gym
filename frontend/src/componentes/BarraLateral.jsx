import { useState } from 'react'
import { NavLink, useNavigate } from 'react-router-dom'
import { useSesion } from '../contexto/Sesion.jsx'

export const SECCIONES = [
  { ruta: '/socios', texto: 'Socios', icono: 'bi-people-fill' },
  { ruta: '/planes', texto: 'Planes', icono: 'bi-tags-fill' },
  { ruta: '/membresias', texto: 'Membresías', icono: 'bi-person-badge-fill' },
  { ruta: '/pagos', texto: 'Pagos', icono: 'bi-cash-coin' },
  { ruta: '/pedidos', texto: 'Pedidos', icono: 'bi-bag-check-fill' },
  { ruta: '/entrenadores', texto: 'Entrenadores', icono: 'bi-stopwatch-fill' },
  { ruta: '/clases', texto: 'Clases', icono: 'bi-calendar-week-fill' },
  { ruta: '/reservas', texto: 'Reservas', icono: 'bi-bookmark-check-fill' },
  { ruta: '/asistencias', texto: 'Asistencias', icono: 'bi-door-open-fill' },
]

export default function BarraLateral() {
  const [abierta, setAbierta] = useState(false)
  const cerrar = () => setAbierta(false)
  const { usuario, esAdmin, cerrarSesion } = useSesion()
  const navegar = useNavigate()

  const salir = () => {
    cerrarSesion()
    navegar('/login', { replace: true })
  }

  return (
    <>
      <header className="barra-movil d-lg-none">
        <span className="marca">PULSO<span className="marca-acento">GYM</span></span>
        <button className="btn btn-icono" onClick={() => setAbierta(!abierta)} aria-label="Abrir menú">
          <i className={`bi ${abierta ? 'bi-x-lg' : 'bi-list'}`} />
        </button>
      </header>

      <aside className={`barra-lateral ${abierta ? 'abierta' : ''}`}>
        <div className="marca d-none d-lg-block mb-4">
          <i className="bi bi-heart-pulse-fill marca-acento me-2" />
          PULSO<span className="marca-acento">GYM</span>
        </div>
        <nav className="nav flex-column gap-1">
          <NavLink to="/" end className="enlace-nav" onClick={cerrar}>
            <i className="bi bi-grid-1x2-fill" /> Inicio
          </NavLink>
          {SECCIONES.map((s) => (
            <NavLink key={s.ruta} to={s.ruta} className="enlace-nav" onClick={cerrar}>
              <i className={`bi ${s.icono}`} /> {s.texto}
            </NavLink>
          ))}
          {esAdmin && (
            <NavLink to="/usuarios" className="enlace-nav" onClick={cerrar}>
              <i className="bi bi-shield-lock-fill" /> Usuarios
            </NavLink>
          )}
        </nav>
        <div className="caja-usuario">
          <div className="avatar">{usuario?.nombre?.charAt(0)}</div>
          <div className="flex-grow-1 overflow-hidden">
            <div className="fw-semibold text-truncate">{usuario?.nombre}</div>
            <small className="texto-suave">{esAdmin ? 'Administrador' : 'Recepción'}</small>
          </div>
          <button className="btn btn-icono" title="Cerrar sesión" onClick={salir}>
            <i className="bi bi-box-arrow-right" />
          </button>
        </div>
      </aside>
      {abierta && <div className="velo d-lg-none" onClick={cerrar} />}
    </>
  )
}
