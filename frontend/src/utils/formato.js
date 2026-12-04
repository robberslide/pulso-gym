export const formatoPeso = (valor) =>
  valor == null ? '—' : new Intl.NumberFormat('es-CL', { style: 'currency', currency: 'CLP' }).format(valor)

export const formatoFecha = (fecha) => {
  if (!fecha) return '—'
  const [a, m, d] = fecha.split('-')
  return `${d}-${m}-${a}`
}

export const formatoHora = (hora) => (hora ? hora.slice(0, 5) : '—')

export const nombreCompleto = (p) => (p ? `${p.nombre} ${p.apellido}` : '—')

export const capitalizar = (t) => (t ? t.charAt(0) + t.slice(1).toLowerCase() : '—')

// Días guardados sin tilde en la BD → texto con tilde para mostrar
const DIAS_CON_TILDE = { MIERCOLES: 'Miércoles', SABADO: 'Sábado' }
export const nombreDia = (dia) => (dia ? DIAS_CON_TILDE[dia] || capitalizar(dia) : '—')

const METODOS_CON_TILDE = { DEBITO: 'Débito', CREDITO: 'Crédito' }
export const nombreMetodo = (m) => (m ? METODOS_CON_TILDE[m] || capitalizar(m) : '—')
