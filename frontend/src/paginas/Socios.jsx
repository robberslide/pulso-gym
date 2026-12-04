import PaginaCrud from '../componentes/PaginaCrud.jsx'
import socioServicio from '../servicios/socioServicio.js'
import { formatoFecha, nombreCompleto } from '../utils/formato.js'

const columnas = [
  { titulo: 'RUT', valor: (s) => s.rut },
  { titulo: 'Nombre', valor: (s) => <strong>{nombreCompleto(s)}</strong> },
  { titulo: 'Email', valor: (s) => s.email },
  { titulo: 'Teléfono', valor: (s) => s.telefono || '—' },
  { titulo: 'Nacimiento', valor: (s) => formatoFecha(s.fechaNacimiento) },
]

const campos = [
  { nombre: 'rut', etiqueta: 'RUT', requerido: true, placeholder: '12.345.678-9' },
  { nombre: 'email', etiqueta: 'Email', tipo: 'email', requerido: true },
  { nombre: 'nombre', etiqueta: 'Nombre', requerido: true },
  { nombre: 'apellido', etiqueta: 'Apellido', requerido: true },
  { nombre: 'telefono', etiqueta: 'Teléfono', placeholder: '+569…' },
  { nombre: 'fechaNacimiento', etiqueta: 'Fecha de nacimiento', tipo: 'date' },
]

export default function Socios() {
  return (
    <PaginaCrud
      titulo="Socios"
      singular="Socio"
      icono="bi-people-fill"
      descripcion="Personas inscritas en el gimnasio."
      servicio={socioServicio}
      columnas={columnas}
      campos={campos}
      textoBusqueda={(s) => `${s.rut} ${s.nombre} ${s.apellido} ${s.email}`}
      nombreRegistro={nombreCompleto}
    />
  )
}
