import PaginaCrud from '../componentes/PaginaCrud.jsx'
import Insignia from '../componentes/Insignia.jsx'
import membresiaServicio from '../servicios/membresiaServicio.js'
import socioServicio from '../servicios/socioServicio.js'
import planServicio from '../servicios/planServicio.js'
import { formatoFecha, nombreCompleto } from '../utils/formato.js'

const columnas = [
  { titulo: 'Socio', valor: (m) => <strong>{nombreCompleto(m.socio)}</strong> },
  { titulo: 'Plan', valor: (m) => m.plan?.nombre },
  { titulo: 'Inicio', valor: (m) => formatoFecha(m.fechaInicio) },
  { titulo: 'Término', valor: (m) => formatoFecha(m.fechaFin) },
  { titulo: 'Estado', valor: (m) => <Insignia valor={m.estado} /> },
]

const campos = [
  { nombre: 'socio', etiqueta: 'Socio', tipo: 'relacion', servicio: socioServicio, textoOpcion: (s) => `${nombreCompleto(s)} (${s.rut})`, requerido: true },
  { nombre: 'plan', etiqueta: 'Plan', tipo: 'relacion', servicio: planServicio, textoOpcion: (p) => p.nombre, requerido: true },
  { nombre: 'fechaInicio', etiqueta: 'Fecha de inicio', tipo: 'date', requerido: true },
  { nombre: 'fechaFin', etiqueta: 'Fecha de término', tipo: 'date', requerido: true },
  {
    nombre: 'estado', etiqueta: 'Estado', tipo: 'select', requerido: true, porDefecto: 'ACTIVA',
    opciones: [
      { valor: 'ACTIVA', texto: 'Activa' },
      { valor: 'SUSPENDIDA', texto: 'Suspendida' },
      { valor: 'VENCIDA', texto: 'Vencida' },
    ],
  },
]

export default function Membresias() {
  return (
    <PaginaCrud
      titulo="Membresías"
      singular="Membresía"
      femenino
      icono="bi-person-badge-fill"
      descripcion="Relación entre un socio y el plan que contrató."
      servicio={membresiaServicio}
      columnas={columnas}
      campos={campos}
      textoBusqueda={(m) => `${nombreCompleto(m.socio)} ${m.plan?.nombre} ${m.estado}`}
      nombreRegistro={(m) => `${nombreCompleto(m.socio)} - ${m.plan?.nombre}`}
    />
  )
}
