import PaginaCrud from '../componentes/PaginaCrud.jsx'
import pagoServicio from '../servicios/pagoServicio.js'
import membresiaServicio from '../servicios/membresiaServicio.js'
import { nombreMetodo, formatoFecha, formatoPeso, nombreCompleto } from '../utils/formato.js'

const textoMembresia = (m) => (m ? `#${m.id} · ${nombreCompleto(m.socio)} · ${m.plan?.nombre}` : '—')

const columnas = [
  { titulo: 'Membresía', valor: (p) => textoMembresia(p.membresia) },
  { titulo: 'Monto', valor: (p) => <strong>{formatoPeso(p.monto)}</strong> },
  { titulo: 'Fecha', valor: (p) => formatoFecha(p.fechaPago) },
  { titulo: 'Método', valor: (p) => <span className="insignia insignia-gris">{nombreMetodo(p.metodoPago)}</span> },
]

const campos = [
  { nombre: 'membresia', etiqueta: 'Membresía', tipo: 'relacion', servicio: membresiaServicio, textoOpcion: textoMembresia, requerido: true, ancho: 'completo' },
  { nombre: 'monto', etiqueta: 'Monto (CLP)', tipo: 'number', min: 1, requerido: true },
  { nombre: 'fechaPago', etiqueta: 'Fecha de pago', tipo: 'date', requerido: true },
  {
    nombre: 'metodoPago', etiqueta: 'Método de pago', tipo: 'select', requerido: true,
    opciones: ['EFECTIVO', 'DEBITO', 'CREDITO', 'TRANSFERENCIA'].map((m) => ({ valor: m, texto: nombreMetodo(m) })),
  },
]

export default function Pagos() {
  return (
    <PaginaCrud
      titulo="Pagos"
      singular="Pago"
      icono="bi-cash-coin"
      descripcion="Pagos registrados para cada membresía."
      servicio={pagoServicio}
      columnas={columnas}
      campos={campos}
      textoBusqueda={(p) => `${textoMembresia(p.membresia)} ${p.metodoPago}`}
      nombreRegistro={(p) => `${formatoPeso(p.monto)} del ${formatoFecha(p.fechaPago)}`}
    />
  )
}
