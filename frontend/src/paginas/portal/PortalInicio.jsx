import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useSesion } from '../../contexto/Sesion.jsx'
import portalServicio from '../../servicios/portalServicio.js'
import { mensajeDeError } from '../../api/cliente.js'
import { formatoFecha, formatoHora } from '../../utils/formato.js'
import { useCarrito } from '../../contexto/Carrito.jsx'
import { diasEntre, fechaLarga, hoyIso, membresiaActual, membresiaProgramada } from '../../utils/fechas.js'

export default function PortalInicio() {
  const { usuario } = useSesion()
  const { totalUnidades } = useCarrito()
  const [datos, setDatos] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    const id = usuario.socioId
    Promise.all([portalServicio.membresias(id), portalServicio.reservas(id), portalServicio.asistencias(id)])
      .then(([membresias, reservas, asistencias]) => setDatos({ membresias, reservas, asistencias }))
      .catch((e) => setError(mensajeDeError(e)))
  }, [usuario.socioId])

  if (error) return <div className="alerta-gym">{error}</div>
  if (!datos) return <div className="estado-vacio"><span className="spinner-border marca-acento" /></div>

  const hoy = hoyIso()
  const actual = membresiaActual(datos.membresias, hoy)
  const programada = membresiaProgramada(datos.membresias, hoy)
  const proximas = datos.reservas
    .filter((r) => r.estado === 'CONFIRMADA' && r.fecha >= hoy)
    .sort((a, b) => a.fecha.localeCompare(b.fecha))
    .slice(0, 3)
  const mes = hoy.slice(0, 7)
  const asistenciasMes = datos.asistencias.filter((a) => a.fecha.startsWith(mes)).length

  let progreso = 0
  let diasRestantes = 0
  if (actual) {
    const total = diasEntre(actual.fechaInicio, actual.fechaFin) + 1
    diasRestantes = diasEntre(hoy, actual.fechaFin)
    progreso = Math.min(100, Math.round(((total - diasRestantes) / total) * 100))
  }

  return (
    <section>
      <h1 className="titulo-pagina mb-1">Hola, {usuario.nombre.split(' ')[0]} 👋</h1>
      <p className="texto-suave mb-4">Este es el resumen de tu entrenamiento.</p>

      {totalUnidades > 0 && (
        <div className="aviso-carrito mb-3">
          <span><i className="bi bi-cart3 me-2" />Tienes {totalUnidades} plan(es) esperando en tu carrito.</span>
          <Link to="/portal/carrito" className="enlace-acento">Terminar compra</Link>
        </div>
      )}

      <div className="row g-3 mb-3">
        <div className="col-lg-7">
          <div className="tarjeta h-100 tarjeta-membresia">
            <p className="hero-etiqueta mb-2">Tu membresía</p>
            {actual ? (
              <>
                <div className="d-flex justify-content-between align-items-start flex-wrap gap-2">
                  <h2 className="cifra mb-0">{actual.plan.nombre}</h2>
                  <span className={`insignia ${actual.plan.incluyeClases ? 'insignia-verde' : 'insignia-gris'}`}>
                    {actual.plan.incluyeClases ? 'Incluye clases' : 'Solo sala de máquinas'}
                  </span>
                </div>
                <p className="texto-suave mb-2">
                  Vigente hasta el {formatoFecha(actual.fechaFin)} ·{' '}
                  <strong className={diasRestantes <= 5 ? 'texto-alerta' : ''}>
                    {diasRestantes === 0 ? 'vence hoy' : `quedan ${diasRestantes} día(s)`}
                  </strong>
                </p>
                <div className="barra-progreso"><div style={{ width: `${progreso}%` }} /></div>
                {programada ? (
                  <p className="texto-suave mt-3 mb-0">
                    <i className="bi bi-arrow-repeat marca-acento me-1" />
                    Renovación programada: {programada.plan.nombre} desde el {formatoFecha(programada.fechaInicio)}
                  </p>
                ) : (
                  <Link to="/portal/planes" className="btn btn-fantasma btn-sm mt-3">
                    <i className="bi bi-arrow-repeat me-1" />Renovar ahora
                  </Link>
                )}
              </>
            ) : (
              <>
                <h2 className="cifra mb-1">Sin plan activo</h2>
                <p className="texto-suave">
                  {programada
                    ? `Tu plan ${programada.plan.nombre} comienza el ${formatoFecha(programada.fechaInicio)}.`
                    : 'Contrata un plan para empezar a entrenar y reservar clases.'}
                </p>
                <Link to="/portal/planes" className="btn btn-acento">Ver planes</Link>
              </>
            )}
          </div>
        </div>
        <div className="col-lg-5">
          <div className="row g-3 h-100">
            <div className="col-6 col-lg-12">
              <div className="tarjeta-stat">
                <i className="bi bi-door-open-fill" />
                <span className="cifra">{asistenciasMes}</span>
                <span className="texto-suave">asistencias este mes</span>
              </div>
            </div>
            <div className="col-6 col-lg-12">
              <div className="tarjeta-stat">
                <i className="bi bi-bookmark-check-fill" />
                <span className="cifra">{proximas.length}</span>
                <span className="texto-suave">clases reservadas</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div className="tarjeta">
        <div className="d-flex justify-content-between align-items-center mb-3">
          <h5 className="mb-0"><i className="bi bi-calendar-event marca-acento me-2" />Tus próximas clases</h5>
          <Link to="/portal/clases" className="enlace-acento">Reservar</Link>
        </div>
        {proximas.length === 0 ? (
          <p className="texto-suave mb-0">No tienes clases reservadas.</p>
        ) : (
          <ul className="lista-simple">
            {proximas.map((r) => (
              <li key={r.id}>
                <span><strong>{r.clase.nombre}</strong> · {formatoHora(r.clase.horaInicio)}</span>
                <span className="texto-suave">{fechaLarga(r.fecha)}</span>
              </li>
            ))}
          </ul>
        )}
      </div>
    </section>
  )
}
