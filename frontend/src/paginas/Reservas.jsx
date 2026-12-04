import PaginaCrud from '../componentes/PaginaCrud.jsx'
import Insignia from '../componentes/Insignia.jsx'
import reservaServicio from '../servicios/reservaServicio.js'
import socioServicio from '../servicios/socioServicio.js'
import claseServicio from '../servicios/claseServicio.js'
import { nombreDia, formatoFecha, formatoHora, nombreCompleto } from '../utils/formato.js'

const textoClase = (c) => (c ? `${c.nombre} · ${nombreDia(c.diaSemana)} ${formatoHora(c.horaInicio)}` : '—')

const columnas = [
  { titulo: 'Socio', valor: (r) => <strong>{nombreCompleto(r.socio)}</strong> },
  { titulo: 'Clase', valor: (r) => textoClase(r.clase) },
  { titulo: 'Fecha', valor: (r) => formatoFecha(r.fecha) },
  { titulo: 'Estado', valor: (r) => <Insignia valor={r.estado} /> },
]

const campos = [
  { nombre: 'socio', etiqueta: 'Socio', tipo: 'relacion', servicio: socioServicio, textoOpcion: (s) => `${nombreCompleto(s)} (${s.rut})`, requerido: true },
  { nombre: 'clase', etiqueta: 'Clase', tipo: 'relacion', servicio: claseServicio, textoOpcion: textoClase, requerido: true },
  { nombre: 'fecha', etiqueta: 'Fecha', tipo: 'date', requerido: true },
  {
    nombre: 'estado', etiqueta: 'Estado', tipo: 'select', requerido: true, porDefecto: 'CONFIRMADA',
    opciones: [
      { valor: 'CONFIRMADA', texto: 'Confirmada' },
      { valor: 'CANCELADA', texto: 'Cancelada' },
    ],
  },
]

export default function Reservas() {
  return (
    <PaginaCrud
      titulo="Reservas"
      singular="Reserva"
      femenino
      icono="bi-bookmark-check-fill"
      descripcion="Cupos reservados por los socios en las clases."
      servicio={reservaServicio}
      columnas={columnas}
      campos={campos}
      textoBusqueda={(r) => `${nombreCompleto(r.socio)} ${r.clase?.nombre} ${r.estado}`}
      nombreRegistro={(r) => `${nombreCompleto(r.socio)} en ${r.clase?.nombre}`}
    />
  )
}
