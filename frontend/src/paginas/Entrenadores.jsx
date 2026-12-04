import PaginaCrud from '../componentes/PaginaCrud.jsx'
import entrenadorServicio from '../servicios/entrenadorServicio.js'
import { nombreCompleto } from '../utils/formato.js'

const columnas = [
  { titulo: 'Nombre', valor: (e) => <strong>{nombreCompleto(e)}</strong> },
  { titulo: 'Especialidad', valor: (e) => <span className="insignia insignia-gris">{e.especialidad}</span> },
  { titulo: 'Email', valor: (e) => e.email },
  { titulo: 'Teléfono', valor: (e) => e.telefono || '—' },
]

const campos = [
  { nombre: 'nombre', etiqueta: 'Nombre', requerido: true },
  { nombre: 'apellido', etiqueta: 'Apellido', requerido: true },
  { nombre: 'especialidad', etiqueta: 'Especialidad', requerido: true, placeholder: 'Ej: Crossfit' },
  { nombre: 'email', etiqueta: 'Email', tipo: 'email', requerido: true },
  { nombre: 'telefono', etiqueta: 'Teléfono' },
]

export default function Entrenadores() {
  return (
    <PaginaCrud
      titulo="Entrenadores"
      singular="Entrenador"
      icono="bi-stopwatch-fill"
      descripcion="Equipo de profesionales que dicta las clases."
      servicio={entrenadorServicio}
      columnas={columnas}
      campos={campos}
      textoBusqueda={(e) => `${e.nombre} ${e.apellido} ${e.especialidad} ${e.email}`}
      nombreRegistro={nombreCompleto}
    />
  )
}
