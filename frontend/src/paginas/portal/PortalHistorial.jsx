import { useEffect, useState } from 'react'
import { useSesion } from '../../contexto/Sesion.jsx'
import Insignia from '../../componentes/Insignia.jsx'
import portalServicio from '../../servicios/portalServicio.js'
import { mensajeDeError } from '../../api/cliente.js'
import { nombreMetodo, formatoFecha, formatoHora, formatoPeso } from '../../utils/formato.js'

const resumenDetalle = (p) => p.detalles.map((d) => `${d.cantidad}× ${d.plan.nombre}`).join(', ')

const PESTANAS = [
  {
    clave: 'pedidos', texto: 'Pedidos',
    columnas: ['N°', 'Fecha', 'Planes', 'Total', 'Método', 'Estado'],
    fila: (p) => [`#${p.id}`, formatoFecha(p.fecha), resumenDetalle(p), <strong>{formatoPeso(p.total)}</strong>, nombreMetodo(p.metodoPago), <Insignia valor={p.estado} />],
  },
  {
    clave: 'membresias', texto: 'Membresías',
    columnas: ['Plan', 'Inicio', 'Término', 'Estado'],
    fila: (m) => [m.plan.nombre, formatoFecha(m.fechaInicio), formatoFecha(m.fechaFin), <Insignia valor={m.estado} />],
  },
  {
    clave: 'pagos', texto: 'Pagos',
    columnas: ['Fecha', 'Plan', 'Monto', 'Método'],
    fila: (p) => [formatoFecha(p.fechaPago), p.membresia.plan.nombre, <strong>{formatoPeso(p.monto)}</strong>, nombreMetodo(p.metodoPago)],
  },
  {
    clave: 'reservas', texto: 'Reservas',
    columnas: ['Fecha', 'Clase', 'Hora', 'Estado'],
    fila: (r) => [formatoFecha(r.fecha), r.clase.nombre, formatoHora(r.clase.horaInicio), <Insignia valor={r.estado} />],
  },
  {
    clave: 'asistencias', texto: 'Asistencias',
    columnas: ['Fecha', 'Clase', 'Hora de entrada'],
    fila: (a) => [formatoFecha(a.fecha), a.clase.nombre, formatoHora(a.horaEntrada)],
  },
]

export default function PortalHistorial() {
  const { usuario } = useSesion()
  const [activa, setActiva] = useState('pedidos')
  const [datos, setDatos] = useState({})
  const [error, setError] = useState('')

  useEffect(() => {
    if (datos[activa]) return
    portalServicio[activa](usuario.socioId)
      .then((lista) => setDatos((d) => ({ ...d, [activa]: lista })))
      .catch((e) => setError(mensajeDeError(e)))
  }, [activa, datos, usuario.socioId])

  const pestana = PESTANAS.find((p) => p.clave === activa)
  const lista = datos[activa]

  return (
    <section>
      <h1 className="titulo-pagina mb-1">Historial</h1>
      <p className="texto-suave mb-4">Todo lo que has hecho en Pulso Gym.</p>

      <div className="pestanas mb-3" role="tablist">
        {PESTANAS.map((p) => (
          <button key={p.clave} role="tab" aria-selected={activa === p.clave}
            className={`pestana ${activa === p.clave ? 'activa' : ''}`} onClick={() => setActiva(p.clave)}>
            {p.texto}
          </button>
        ))}
      </div>

      <div className="tarjeta">
        {error ? (
          <div className="alerta-gym">{error}</div>
        ) : !lista ? (
          <div className="estado-vacio"><span className="spinner-border marca-acento" /></div>
        ) : lista.length === 0 ? (
          <div className="estado-vacio"><i className="bi bi-inbox" /><p>Sin {pestana.texto.toLowerCase()} por ahora.</p></div>
        ) : (
          <div className="table-responsive">
            <table className="table tabla-gym align-middle mb-0">
              <thead><tr>{pestana.columnas.map((c) => <th key={c}>{c}</th>)}</tr></thead>
              <tbody>
                {lista.map((item) => (
                  <tr key={item.id}>{pestana.fila(item).map((v, i) => <td key={i}>{v}</td>)}</tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </section>
  )
}
