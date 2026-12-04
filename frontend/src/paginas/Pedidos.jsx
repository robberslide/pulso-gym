import PaginaCrud from '../componentes/PaginaCrud.jsx'
import Insignia from '../componentes/Insignia.jsx'
import pedidoServicio from '../servicios/pedidoServicio.js'
import { nombreMetodo, formatoFecha, formatoPeso, nombreCompleto } from '../utils/formato.js'

const resumenDetalle = (p) => p.detalles.map((d) => `${d.cantidad}× ${d.plan.nombre}`).join(', ')

const columnas = [
  { titulo: 'Socio', valor: (p) => <strong>{nombreCompleto(p.socio)}</strong> },
  { titulo: 'Fecha', valor: (p) => formatoFecha(p.fecha) },
  { titulo: 'Planes', valor: resumenDetalle },
  { titulo: 'Total', valor: (p) => <strong>{formatoPeso(p.total)}</strong> },
  { titulo: 'Método', valor: (p) => nombreMetodo(p.metodoPago) },
  { titulo: 'Estado', valor: (p) => <Insignia valor={p.estado} /> },
]

// Desde el panel solo se edita el estado y el método de pago
const campos = [
  {
    nombre: 'estado', etiqueta: 'Estado', tipo: 'select', requerido: true,
    opciones: [{ valor: 'PAGADO', texto: 'Pagado' }, { valor: 'ANULADO', texto: 'Anulado' }],
  },
  {
    nombre: 'metodoPago', etiqueta: 'Método de pago', tipo: 'select', requerido: true,
    opciones: ['EFECTIVO', 'DEBITO', 'CREDITO', 'TRANSFERENCIA'].map((m) => ({ valor: m, texto: nombreMetodo(m) })),
  },
]

export default function Pedidos() {
  return (
    <PaginaCrud
      titulo="Pedidos"
      singular="Pedido"
      icono="bi-bag-check-fill"
      descripcion="Compras que hacen los clientes desde el carrito del portal."
      servicio={pedidoServicio}
      columnas={columnas}
      campos={campos}
      puedeCrear={false}
      textoBusqueda={(p) => `${nombreCompleto(p.socio)} ${resumenDetalle(p)} ${p.estado}`}
      nombreRegistro={(p) => `pedido #${p.id}`}
    />
  )
}
