import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useSesion } from '../../contexto/Sesion.jsx'
import { useCarrito, CANTIDAD_MAXIMA } from '../../contexto/Carrito.jsx'
import { useNotificar } from '../../componentes/Notificaciones.jsx'
import planServicio from '../../servicios/planServicio.js'
import portalServicio from '../../servicios/portalServicio.js'
import { mensajeDeError } from '../../api/cliente.js'
import { formatoFecha, formatoPeso } from '../../utils/formato.js'
import { hoyIso, membresiaActual } from '../../utils/fechas.js'

export default function PortalPlanes() {
  const { usuario } = useSesion()
  const { items, agregar, totalUnidades, total } = useCarrito()
  const notificar = useNotificar()
  const [planes, setPlanes] = useState(null)
  const [membresias, setMembresias] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([planServicio.listar(), portalServicio.membresias(usuario.socioId)])
      .then(([p, m]) => {
        setPlanes(p)
        setMembresias(m)
      })
      .catch((e) => setError(mensajeDeError(e)))
  }, [usuario.socioId])

  if (error) return <div className="alerta-gym">{error}</div>
  if (!planes) return <div className="estado-vacio"><span className="spinner-border marca-acento" /></div>

  const actual = membresiaActual(membresias, hoyIso())
  const cantidadEnCarrito = (planId) => items.find((i) => i.plan.id === planId)?.cantidad ?? 0

  const agregarAlCarrito = (plan) => {
    if (cantidadEnCarrito(plan.id) >= CANTIDAD_MAXIMA) {
      notificar(`Puedes llevar hasta ${CANTIDAD_MAXIMA} unidades de un plan`, 'error')
      return
    }
    agregar(plan)
    notificar(`${plan.nombre} agregado al carrito`)
  }

  return (
    <section>
      <h1 className="titulo-pagina mb-1">Planes</h1>
      <p className="texto-suave mb-4">
        {actual
          ? `Tienes el plan ${actual.plan.nombre} hasta el ${formatoFecha(actual.fechaFin)}. Lo que compres empezará cuando termine.`
          : 'Agrega uno o más planes al carrito. Si llevas varios, se usan uno después del otro.'}
      </p>

      <div className="row g-3">
        {planes.map((p) => {
          const enCarrito = cantidadEnCarrito(p.id)
          const esActual = actual?.plan.id === p.id
          return (
            <div key={p.id} className="col-md-6 col-xl-4">
              <div className={`tarjeta tarjeta-plan h-100 ${esActual ? 'tarjeta-plan-actual' : ''}`}>
                {esActual && <span className="cinta-plan">Tu plan actual</span>}
                <h3 className="cifra mb-1">{p.nombre}</h3>
                <p className="texto-suave mb-3">{p.descripcion}</p>
                <div className="mb-3">
                  <span className="precio-plan">{formatoPeso(p.precioMensual)}</span>
                  <span className="texto-suave"> / mes</span>
                </div>
                <ul className="lista-check mb-4">
                  <li><i className="bi bi-check2" /> Sala de máquinas</li>
                  <li className={p.incluyeClases ? '' : 'tachado'}>
                    <i className={`bi ${p.incluyeClases ? 'bi-check2' : 'bi-x'}`} /> Clases grupales
                  </li>
                  <li><i className="bi bi-check2" /> {p.duracionMeses} mes(es) · total {formatoPeso(p.precioMensual * p.duracionMeses)}</li>
                </ul>
                <button className="btn btn-acento w-100 mt-auto" onClick={() => agregarAlCarrito(p)}>
                  <i className="bi bi-cart-plus me-1" />
                  {esActual ? 'Renovar' : 'Agregar al carrito'}
                </button>
                {enCarrito > 0 && <p className="texto-suave small text-center mt-2 mb-0">En tu carrito: {enCarrito}</p>}
              </div>
            </div>
          )
        })}
      </div>

      {totalUnidades > 0 && (
        <div className="barra-carrito">
          <span><i className="bi bi-cart3 me-2" />{totalUnidades} plan(es) · <strong>{formatoPeso(total)}</strong></span>
          <Link to="/portal/carrito" className="btn btn-acento">Ir al carrito</Link>
        </div>
      )}
    </section>
  )
}
