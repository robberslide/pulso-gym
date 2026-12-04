import { useEffect, useState } from 'react'
import { useSesion } from '../../contexto/Sesion.jsx'
import { useNotificar } from '../../componentes/Notificaciones.jsx'
import claseServicio from '../../servicios/claseServicio.js'
import portalServicio from '../../servicios/portalServicio.js'
import { mensajeDeError } from '../../api/cliente.js'
import { nombreDia, formatoHora, nombreCompleto } from '../../utils/formato.js'
import { ORDEN_DIAS, fechaLarga, hoyIso, membresiaActual, proximasFechas } from '../../utils/fechas.js'

export default function PortalClases() {
  const { usuario } = useSesion()
  const notificar = useNotificar()
  const [clases, setClases] = useState(null)
  const [reservas, setReservas] = useState([])
  const [membresias, setMembresias] = useState([])
  const [error, setError] = useState('')
  const [claseElegida, setClaseElegida] = useState(null)
  const [fecha, setFecha] = useState('')
  const [cupos, setCupos] = useState(null)
  const [guardando, setGuardando] = useState(false)
  const [aCancelar, setACancelar] = useState(null)

  const cargar = () =>
    Promise.all([claseServicio.listar(), portalServicio.reservas(usuario.socioId), portalServicio.membresias(usuario.socioId)])
      .then(([c, r, m]) => {
        setClases(c)
        setReservas(r)
        setMembresias(m)
      })
      .catch((e) => setError(mensajeDeError(e)))

  useEffect(() => {
    cargar()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  // Al elegir una fecha se consulta cuántos cupos quedan
  useEffect(() => {
    if (!claseElegida || !fecha) return
    setCupos(null)
    portalServicio.cupos(claseElegida.id, fecha).then(setCupos).catch(() => setCupos(null))
  }, [claseElegida, fecha])

  if (error) return <div className="alerta-gym">{error}</div>
  if (!clases) return <div className="estado-vacio"><span className="spinner-border marca-acento" /></div>

  const hoy = hoyIso()
  const actual = membresiaActual(membresias, hoy)
  const proximas = reservas
    .filter((r) => r.estado === 'CONFIRMADA' && r.fecha >= hoy)
    .sort((a, b) => a.fecha.localeCompare(b.fecha))

  const abrirReserva = (clase) => {
    const fechas = proximasFechas(clase.diaSemana)
    setClaseElegida({ ...clase, fechas })
    setFecha(fechas[0] || '')
    setCupos(null)
  }

  const reservar = async () => {
    setGuardando(true)
    try {
      await portalServicio.reservar(usuario.socioId, claseElegida.id, fecha)
      notificar(`Reservaste ${claseElegida.nombre} para el ${fechaLarga(fecha)}`)
      setClaseElegida(null)
      cargar()
    } catch (e) {
      notificar(mensajeDeError(e), 'error')
    } finally {
      setGuardando(false)
    }
  }

  const cancelar = async () => {
    try {
      await portalServicio.cancelarReserva(usuario.socioId, aCancelar.id)
      notificar('Reserva cancelada')
      cargar()
    } catch (e) {
      notificar(mensajeDeError(e), 'error')
    } finally {
      setACancelar(null)
    }
  }

  return (
    <section>
      <h1 className="titulo-pagina mb-1">Clases</h1>
      <p className="texto-suave mb-4">Reserva tu cupo con hasta 30 días de anticipación.</p>

      {!actual && <div className="alerta-gym mb-3"><i className="bi bi-info-circle me-2" />Necesitas un plan activo para reservar clases.</div>}
      {actual && !actual.plan.incluyeClases && (
        <div className="alerta-gym mb-3"><i className="bi bi-info-circle me-2" />Tu plan {actual.plan.nombre} no incluye clases grupales. Cámbiate a Full para reservar.</div>
      )}

      <div className="tarjeta mb-4">
        <h5 className="mb-3"><i className="bi bi-bookmark-check marca-acento me-2" />Mis reservas</h5>
        {proximas.length === 0 ? (
          <p className="texto-suave mb-0">Aún no tienes clases reservadas.</p>
        ) : (
          <ul className="lista-simple">
            {proximas.map((r) => (
              <li key={r.id} className="align-items-center">
                <span>
                  <strong>{r.clase.nombre}</strong> · {formatoHora(r.clase.horaInicio)}
                  <span className="d-block texto-suave small">{fechaLarga(r.fecha)}</span>
                </span>
                <button className="btn btn-fantasma btn-sm" onClick={() => setACancelar(r)}>Cancelar</button>
              </li>
            ))}
          </ul>
        )}
      </div>

      <h5 className="mb-3">Horario semanal</h5>
      <div className="horario">
        {ORDEN_DIAS.filter((d) => clases.some((c) => c.diaSemana === d)).map((dia) => (
          <div key={dia} className="horario-dia">
            <p className="hero-etiqueta mb-2">{nombreDia(dia)}</p>
            {clases.filter((c) => c.diaSemana === dia)
              .sort((a, b) => a.horaInicio.localeCompare(b.horaInicio))
              .map((c) => (
                <div key={c.id} className="tarjeta tarjeta-clase mb-2">
                  <div className="d-flex justify-content-between align-items-start gap-2">
                    <div>
                      <strong>{c.nombre}</strong>
                      <div className="texto-suave small">
                        <i className="bi bi-clock me-1" />{formatoHora(c.horaInicio)} · {nombreCompleto(c.entrenador)}
                      </div>
                    </div>
                    <button className="btn btn-acento btn-sm" onClick={() => abrirReserva(c)}>Reservar</button>
                  </div>
                  {c.descripcion && <p className="texto-suave small mb-0 mt-2">{c.descripcion}</p>}
                </div>
              ))}
          </div>
        ))}
      </div>

      {claseElegida && (
        <div className="modal-fondo" onClick={() => !guardando && setClaseElegida(null)}>
          <div className="modal-caja modal-chica" onClick={(e) => e.stopPropagation()}>
            <h4 className="titulo-modal mb-1">Reservar {claseElegida.nombre}</h4>
            <p className="texto-suave mb-3">{nombreDia(claseElegida.diaSemana)} a las {formatoHora(claseElegida.horaInicio)} con {nombreCompleto(claseElegida.entrenador)}</p>
            <p className="form-label mb-2">Elige la fecha</p>
            <div className="fechas-opciones mb-3">
              {claseElegida.fechas.map((f) => (
                <button key={f} type="button" className={`metodo ${fecha === f ? 'activo' : ''}`} onClick={() => setFecha(f)}
                  aria-pressed={fecha === f}>
                  {fechaLarga(f)}
                </button>
              ))}
            </div>
            <p className="texto-suave small mb-3">
              <i className="bi bi-people me-1" />
              {cupos == null ? 'Consultando cupos…' : `${cupos} de ${claseElegida.cupoMaximo} cupos disponibles`}
            </p>
            <div className="d-flex gap-2">
              <button className="btn btn-fantasma flex-fill" onClick={() => setClaseElegida(null)} disabled={guardando}>Cancelar</button>
              <button className="btn btn-acento flex-fill" onClick={reservar} disabled={guardando || !fecha || cupos === 0}>
                {guardando ? <span className="spinner-border spinner-border-sm" /> : 'Confirmar reserva'}
              </button>
            </div>
          </div>
        </div>
      )}

      {aCancelar && (
        <div className="modal-fondo" onClick={() => setACancelar(null)}>
          <div className="modal-caja modal-chica text-center" onClick={(e) => e.stopPropagation()}>
            <h5 className="mb-2">¿Cancelar tu reserva?</h5>
            <p className="texto-suave mb-4">{aCancelar.clase.nombre}, {fechaLarga(aCancelar.fecha)}</p>
            <div className="d-flex gap-2 justify-content-center">
              <button className="btn btn-fantasma" onClick={() => setACancelar(null)}>Volver</button>
              <button className="btn btn-peligro" onClick={cancelar}>Sí, cancelar</button>
            </div>
          </div>
        </div>
      )}
    </section>
  )
}
