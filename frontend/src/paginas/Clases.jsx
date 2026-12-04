import PaginaCrud from '../componentes/PaginaCrud.jsx'
import claseServicio from '../servicios/claseServicio.js'
import entrenadorServicio from '../servicios/entrenadorServicio.js'
import { nombreDia, formatoHora, nombreCompleto } from '../utils/formato.js'

const DIAS = ['LUNES', 'MARTES', 'MIERCOLES', 'JUEVES', 'VIERNES', 'SABADO', 'DOMINGO']

const columnas = [
  { titulo: 'Clase', valor: (c) => <strong>{c.nombre}</strong> },
  { titulo: 'Día', valor: (c) => nombreDia(c.diaSemana) },
  { titulo: 'Hora', valor: (c) => formatoHora(c.horaInicio) },
  { titulo: 'Cupo', valor: (c) => c.cupoMaximo },
  { titulo: 'Entrenador', valor: (c) => nombreCompleto(c.entrenador) },
]

const campos = [
  { nombre: 'nombre', etiqueta: 'Nombre', requerido: true, placeholder: 'Ej: Yoga' },
  { nombre: 'entrenador', etiqueta: 'Entrenador', tipo: 'relacion', servicio: entrenadorServicio, textoOpcion: (e) => `${nombreCompleto(e)} · ${e.especialidad}`, requerido: true },
  { nombre: 'diaSemana', etiqueta: 'Día', tipo: 'select', requerido: true, opciones: DIAS.map((d) => ({ valor: d, texto: nombreDia(d) })) },
  { nombre: 'horaInicio', etiqueta: 'Hora de inicio', tipo: 'time', requerido: true },
  { nombre: 'cupoMaximo', etiqueta: 'Cupo máximo', tipo: 'number', min: 1, requerido: true },
  { nombre: 'descripcion', etiqueta: 'Descripción', tipo: 'textarea' },
]

export default function Clases() {
  return (
    <PaginaCrud
      titulo="Clases"
      singular="Clase"
      femenino
      icono="bi-calendar-week-fill"
      descripcion="Horario semanal de clases grupales."
      servicio={claseServicio}
      columnas={columnas}
      campos={campos}
      textoBusqueda={(c) => `${c.nombre} ${c.diaSemana} ${nombreCompleto(c.entrenador)}`}
      nombreRegistro={(c) => c.nombre}
    />
  )
}
