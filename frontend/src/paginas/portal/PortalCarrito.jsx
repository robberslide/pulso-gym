import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useSesion } from '../../contexto/Sesion.jsx'
import { useCarrito, CANTIDAD_MAXIMA } from '../../contexto/Carrito.jsx'
import { useNotificar } from '../../componentes/Notificaciones.jsx'
import portalServicio from '../../servicios/portalServicio.js'
import { mensajeDeError } from '../../api/cliente.js'
import { formatoFecha, formatoPeso } from '../../utils/formato.js'
import { inicioSiguiente, periodosDelCarrito } from '../../utils/fechas.js'

const METODOS = [
  { valor: 'DEBITO', texto: 'Débito', icono: 'bi-credit-card' },
  { valor: 'CREDITO', texto: 'Crédito', icono: 'bi-credit-card-2-front' },
  { valor: 'TRANSFERENCIA', texto: 'Transferencia', icono: 'bi-bank' },
]

export default function PortalCarrito() {
  const { usuario } = useSesion()
  const { items, cambiarCantidad, quitar, vaciar, total, totalUnidades } = useCarrito()
  const notificar = useNotificar()
  const navegar = useNavigate()
  const [membresias, setMembresias] = useState(null)
  const [metodo, setMetodo] = useState('DEBITO')
  const [pagando, setPagando] = useState(false)

  useEffect(() => {
    portalServicio.membresias(usuario.socioId).then(setMembresias).catch(() => setMembresias([]))
  }, [usuario.socioId])

  if (items.length === 0) {
    return (
      <section>
        <h1 className="titulo-pagina mb-4">Carrito</h1>
        <div className="tarjeta estado-vacio">
          <i className="bi bi-cart-x" />
          <p>Tu carrito está vacío.</p>
          <Link to="/portal/planes" className="btn btn-acento">Ver planes</Link>
        </div>
      </section>
    )
  }

  const periodos = membresias ? periodosDelCarrito(items, inicioSiguiente(membresias)) : []

  const pagar = async () => {
    setPagando(true)
    try {
      const pedido = await portalServicio.comprar(
        usuario.socioId,
        items.map((i) => ({ planId: i.plan.id, cantidad: i.cantidad })),
        metodo
      )
      vaciar()
      notificar(`¡Pedido #${pedido.id} pagado! Ya puedes ver tus membresías.`)
      navegar('/portal')
    } catch (e) {
      notificar(mensajeDeError(e), 'error')
      setPagando(false)
    }
  }

  return (
    <section>
      <h1 className="titulo-pagina mb-1">Carrito</h1>
      <p className="texto-suave mb-4">{totalUnidades} plan(es) listos para pagar.</p>

      <div className="row g-3">
        <div className="col-lg-7">
          <div className="tarjeta">
            {items.map(({ plan, cantidad }) => (
              <div key={plan.id} className="item-carrito">
                <div className="flex-grow-1">
                  <strong>{plan.nombre}</strong>
                  <div className="texto-suave small">
                    {plan.duracionMeses} mes(es) · {formatoPeso(plan.precioMensual * plan.duracionMeses)} c/u
                  </div>
                </div>
                <div className="selector-cantidad" aria-label={`Cantidad de ${plan.nombre}`}>
                  <button type="button" onClick={() => cambiarCantidad(plan.id, cantidad - 1)} disabled={cantidad <= 1} aria-label="Restar">
                    <i className="bi bi-dash" />
                  </button>
                  <span>{cantidad}</span>
                  <button type="button" onClick={() => cambiarCantidad(plan.id, cantidad + 1)} disabled={cantidad >= CANTIDAD_MAXIMA} aria-label="Sumar">
                    <i className="bi bi-plus" />
                  </button>
                </div>
                <strong className="subtotal">{formatoPeso(plan.precioMensual * plan.duracionMeses * cantidad)}</strong>
                <button className="btn btn-icono btn-icono-peligro" title={`Quitar ${plan.nombre}`} onClick={() => quitar(plan.id)}>
                  <i className="bi bi-trash3" />
                </button>
              </div>
            ))}
            <div className="d-flex justify-content-between mt-3">
              <Link to="/portal/planes" className="enlace-acento"><i className="bi bi-plus-lg me-1" />Agregar más planes</Link>
              <button className="btn btn-link texto-suave p-0" onClick={vaciar}>Vaciar carrito</button>
            </div>
          </div>

          {periodos.length > 0 && (
            <div className="tarjeta mt-3">
              <h6 className="mb-3"><i className="bi bi-calendar-range marca-acento me-2" />Así quedarán tus membresías</h6>
              <ul className="lista-simple">
                {periodos.map((p, i) => (
                  <li key={i}>
                    <span>{p.plan.nombre}</span>
                    <span className="texto-suave">{formatoFecha(p.desde)} → {formatoFecha(p.hasta)}</span>
                  </li>
                ))}
              </ul>
            </div>
          )}
        </div>

        <div className="col-lg-5">
          <div className="tarjeta resumen-pedido">
            <h5 className="mb-3">Resumen</h5>
            <div className="resumen-compra mb-3">
              {items.map(({ plan, cantidad }) => (
                <div key={plan.id}><span>{cantidad}× {plan.nombre}</span><strong>{formatoPeso(plan.precioMensual * plan.duracionMeses * cantidad)}</strong></div>
              ))}
              <div className="total"><span>Total</span><strong>{formatoPeso(total)}</strong></div>
            </div>
            <p className="form-label mb-2">Método de pago</p>
            <div className="metodos-pago mb-3">
              {METODOS.map((m) => (
                <button key={m.valor} type="button" className={`metodo ${metodo === m.valor ? 'activo' : ''}`}
                  onClick={() => setMetodo(m.valor)} aria-pressed={metodo === m.valor}>
                  <i className={`bi ${m.icono}`} />{m.texto}
                </button>
              ))}
            </div>
            <p className="texto-suave small mb-3"><i className="bi bi-info-circle me-1" />Pago simulado para fines académicos.</p>
            <button className="btn btn-acento w-100 py-2" onClick={pagar} disabled={pagando}>
              {pagando ? <span className="spinner-border spinner-border-sm" /> : `Pagar ${formatoPeso(total)}`}
            </button>
          </div>
        </div>
      </div>
    </section>
  )
}
