import PaginaCrud from '../componentes/PaginaCrud.jsx'
import asistenciaServicio from '../servicios/asistenciaServicio.js'
import socioServicio from '../servicios/socioServicio.js'
import claseServicio from '../servicios/claseServicio.js'
import { nombreDia, formatoFecha, formatoHora, nombreCompleto } from '../utils/formato.js'

const textoClase = (c) => (c ? `${c.nombre} · ${nombreDia(c.diaSemana)} ${formatoHora(c.horaInicio)}` : '—')

const columnas = [
  { titulo: 'Socio', valor: (a) => <strong>{nombreCompleto(a.socio)}</strong> },
  { titulo: 'Clase', valor: (a) => a.clase?.nombre },
  { titulo: 'Fecha', valor: (a) => formatoFecha(a.fecha) },
  { titulo: 'Hora entrada', valor: (a) => formatoHora(a.horaEntrada) },
]

const campos = [
  { nombre: 'socio', etiqueta: 'Socio', tipo: 'relacion', servicio: socioServicio, textoOpcion: (s) => `${nombreCompleto(s)} (${s.rut})`, requerido: true },
  { nombre: 'clase', etiqueta: 'Clase', tipo: 'relacion', servicio: claseServicio, textoOpcion: textoClase, requerido: true },
  { nombre: 'fecha', etiqueta: 'Fecha', tipo: 'date', requerido: true },
  { nombre: 'horaEntrada', etiqueta: 'Hora de entrada', tipo: 'time', requerido: true },
]

export default function Asistencias() {
  return (
    <PaginaCrud
      titulo="Asistencias"
      singular="Asistencia"
      femenino
      icono="bi-door-open-fill"
      descripcion="Registro de entrada de los socios a cada clase."
      servicio={asistenciaServicio}
      columnas={columnas}
      campos={campos}
      textoBusqueda={(a) => `${nombreCompleto(a.socio)} ${a.clase?.nombre}`}
      nombreRegistro={(a) => `${nombreCompleto(a.socio)} - ${formatoFecha(a.fecha)}`}
    />
  )
}
