// Etiqueta de color para estados (ACTIVA, VENCIDA, CONFIRMADA, etc.)
const COLORES = {
  ACTIVA: 'verde', CONFIRMADA: 'verde',
  VENCIDA: 'rojo', CANCELADA: 'rojo',
  SUSPENDIDA: 'ambar',
  ACTIVO: 'verde', INACTIVO: 'rojo',
  ADMIN: 'ambar', RECEPCION: 'gris', CLIENTE: 'verde',
  INCLUIDAS: 'verde', NO_INCLUYE: 'gris',
  PAGADO: 'verde', ANULADO: 'rojo',
}

// Textos con tilde que no salen bien solo capitalizando
const TEXTOS = { RECEPCION: 'Recepción', INCLUIDAS: 'Incluidas', NO_INCLUYE: 'No incluye' }

export default function Insignia({ valor }) {
  if (!valor) return '—'
  return <span className={`insignia insignia-${COLORES[valor] || 'gris'}`}>{TEXTOS[valor] || valor.charAt(0) + valor.slice(1).toLowerCase()}</span>
}
