import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { SECCIONES } from '../componentes/BarraLateral.jsx'
import planServicio from '../servicios/planServicio.js'
import socioServicio from '../servicios/socioServicio.js'
import entrenadorServicio from '../servicios/entrenadorServicio.js'
import membresiaServicio from '../servicios/membresiaServicio.js'
import claseServicio from '../servicios/claseServicio.js'
import reservaServicio from '../servicios/reservaServicio.js'
import pagoServicio from '../servicios/pagoServicio.js'
import asistenciaServicio from '../servicios/asistenciaServicio.js'
import pedidoServicio from '../servicios/pedidoServicio.js'
import { useSesion } from '../contexto/Sesion.jsx'
import { formatoFecha, formatoPeso, nombreCompleto } from '../utils/formato.js'

const SERVICIOS = {
  '/socios': socioServicio, '/planes': planServicio, '/membresias': membresiaServicio, '/pagos': pagoServicio,
  '/pedidos': pedidoServicio, '/entrenadores': entrenadorServicio, '/clases': claseServicio, '/reservas': reservaServicio, '/asistencias': asistenciaServicio,
}

export default function Inicio() {
  const { usuario } = useSesion()
  const [datos, setDatos] = useState(null)
  const [sinConexion, setSinConexion] = useState(false)

  useEffect(() => {
    Promise.all(SECCIONES.map((s) => SERVICIOS[s.ruta].listar()))
      .then((listas) => {
        const porRuta = {}
        SECCIONES.forEach((s, i) => (porRuta[s.ruta] = listas[i]))
        setDatos(porRuta)
      })
      .catch(() => setSinConexion(true))
  }, [])

  const activas = datos?.['/membresias'].filter((m) => m.estado === 'ACTIVA').length ?? 0
  const ingresos = datos?.['/pagos'].reduce((t, p) => t + p.monto, 0) ?? 0
  const hoy = new Date().toISOString().slice(0, 10)
  const proximas = (datos?.['/reservas'] ?? [])
    .filter((r) => r.estado === 'CONFIRMADA' && r.fecha >= hoy)
    .sort((a, b) => a.fecha.localeCompare(b.fecha))
    .slice(0, 5)

  return (
    <section>
      <div className="hero mb-4">
        <div>
          <p className="hero-etiqueta mb-1">Hola, {usuario?.nombre}</p>
          <h1 className="hero-titulo">Entrena el negocio,<br />no solo el cuerpo.</h1>
          <p className="texto-suave mb-0">Administra socios, planes, clases y pagos de Pulso Gym desde un solo lugar.</p>
        </div>
        <div className="hero-cifras">
          <div><span className="cifra">{activas}</span><span className="texto-suave">membresías activas</span></div>
          <div><span className="cifra">{formatoPeso(ingresos)}</span><span className="texto-suave">ingresos registrados</span></div>
        </div>
      </div>

      {sinConexion && (
        <div className="alerta-gym mb-4">
          <i className="bi bi-wifi-off me-2" />No se pudo conectar con la API. Inicia el backend en <code>localhost:8080</code>.
        </div>
      )}

      <div className="row g-3 mb-4">
        {SECCIONES.map((s) => (
          <div key={s.ruta} className="col-6 col-md-4 col-xl-3">
            <Link to={s.ruta} className="tarjeta-stat">
              <i className={`bi ${s.icono}`} />
              <span className="cifra">{datos ? datos[s.ruta].length : '–'}</span>
              <span className="texto-suave">{s.texto}</span>
            </Link>
          </div>
        ))}
      </div>

      <div className="tarjeta">
        <h5 className="mb-3"><i className="bi bi-calendar-event marca-acento me-2" />Próximas reservas</h5>
        {proximas.length === 0 ? (
          <p className="texto-suave mb-0">No hay reservas próximas.</p>
        ) : (
          <ul className="lista-simple">
            {proximas.map((r) => (
              <li key={r.id}>
                <span><strong>{nombreCompleto(r.socio)}</strong> · {r.clase?.nombre}</span>
                <span className="texto-suave">{formatoFecha(r.fecha)}</span>
              </li>
            ))}
          </ul>
        )}
      </div>
    </section>
  )
}
