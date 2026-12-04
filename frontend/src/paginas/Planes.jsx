import PaginaCrud from '../componentes/PaginaCrud.jsx'
import planServicio from '../servicios/planServicio.js'
import Insignia from '../componentes/Insignia.jsx'
import { formatoPeso } from '../utils/formato.js'

const columnas = [
  { titulo: 'Nombre', valor: (p) => <strong>{p.nombre}</strong> },
  { titulo: 'Descripción', valor: (p) => p.descripcion || '—' },
  { titulo: 'Precio mensual', valor: (p) => formatoPeso(p.precioMensual) },
  { titulo: 'Duración', valor: (p) => `${p.duracionMeses} mes(es)` },
  { titulo: 'Clases grupales', valor: (p) => <Insignia valor={p.incluyeClases ? 'INCLUIDAS' : 'NO_INCLUYE'} /> },
]

const campos = [
  { nombre: 'nombre', etiqueta: 'Nombre', requerido: true, placeholder: 'Ej: Full' },
  { nombre: 'precioMensual', etiqueta: 'Precio mensual (CLP)', tipo: 'number', min: 0, requerido: true },
  { nombre: 'duracionMeses', etiqueta: 'Duración (meses)', tipo: 'number', min: 1, requerido: true, porDefecto: 1 },
  { nombre: 'incluyeClases', etiqueta: '¿Incluye clases grupales?', tipo: 'booleano', requerido: true, porDefecto: 'true' },
  { nombre: 'descripcion', etiqueta: 'Descripción', tipo: 'textarea' },
]

export default function Planes() {
  return (
    <PaginaCrud
      titulo="Planes"
      singular="Plan"
      icono="bi-tags-fill"
      descripcion="Planes de suscripción que ofrece el gimnasio."
      servicio={planServicio}
      columnas={columnas}
      campos={campos}
      textoBusqueda={(p) => `${p.nombre} ${p.descripcion ?? ''}`}
      nombreRegistro={(p) => p.nombre}
    />
  )
}
