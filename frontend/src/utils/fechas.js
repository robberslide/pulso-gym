const DIAS = ['DOMINGO', 'LUNES', 'MARTES', 'MIERCOLES', 'JUEVES', 'VIERNES', 'SABADO']
export const ORDEN_DIAS = ['LUNES', 'MARTES', 'MIERCOLES', 'JUEVES', 'VIERNES', 'SABADO', 'DOMINGO']

// Fecha local en formato ISO (AAAA-MM-DD), sin problemas de zona horaria
export function aIso(fecha) {
  const m = String(fecha.getMonth() + 1).padStart(2, '0')
  const d = String(fecha.getDate()).padStart(2, '0')
  return `${fecha.getFullYear()}-${m}-${d}`
}

export const hoyIso = () => aIso(new Date())

export function desdeIso(iso) {
  const [a, m, d] = iso.split('-').map(Number)
  return new Date(a, m - 1, d)
}

// Próximas fechas (desde hoy, incluido) en que cae un día de la semana, dentro de un máximo de días
export function proximasFechas(diaSemana, cantidad = 4, maxDias = 30, desde = new Date()) {
  const resultado = []
  const fecha = new Date(desde.getFullYear(), desde.getMonth(), desde.getDate())
  for (let i = 0; i <= maxDias && resultado.length < cantidad; i++) {
    if (DIAS[fecha.getDay()] === diaSemana) resultado.push(aIso(fecha))
    fecha.setDate(fecha.getDate() + 1)
  }
  return resultado
}

export function diasEntre(desdeIsoTxt, hastaIsoTxt) {
  return Math.round((desdeIso(hastaIsoTxt) - desdeIso(desdeIsoTxt)) / 86400000)
}

// Membresía que cubre el día de hoy (ACTIVA y dentro de las fechas)
export function membresiaActual(membresias, hoy = hoyIso()) {
  return membresias.find((m) => m.estado === 'ACTIVA' && m.fechaInicio <= hoy && m.fechaFin >= hoy) || null
}

// Renovación ya pagada que empieza en el futuro
export function membresiaProgramada(membresias, hoy = hoyIso()) {
  return membresias.find((m) => m.estado === 'ACTIVA' && m.fechaInicio > hoy) || null
}

// "lunes, 7 de diciembre" → "Lunes, 7 de diciembre"
export function fechaLarga(iso) {
  const texto = desdeIso(iso).toLocaleDateString('es-CL', { weekday: 'long', day: 'numeric', month: 'long' })
  return texto.charAt(0).toUpperCase() + texto.slice(1)
}

// Igual que LocalDate.plusMonths de Java: si el día no existe en el mes destino, usa el último día
export function sumarMeses(iso, meses) {
  const [a, m, d] = iso.split('-').map(Number)
  const destino = new Date(a, m - 1 + meses, 1)
  const ultimoDia = new Date(destino.getFullYear(), destino.getMonth() + 1, 0).getDate()
  destino.setDate(Math.min(d, ultimoDia))
  return aIso(destino)
}

export function sumarDias(iso, dias) {
  const f = desdeIso(iso)
  f.setDate(f.getDate() + dias)
  return aIso(f)
}

// Día en que empezaría una membresía nueva: al terminar la última vigente, o hoy
export function inicioSiguiente(membresias, hoy = hoyIso()) {
  const fines = membresias.filter((m) => m.estado === 'ACTIVA' && m.fechaFin >= hoy).map((m) => m.fechaFin).sort()
  return fines.length ? sumarDias(fines[fines.length - 1], 1) : hoy
}

// Periodos que generará el carrito, uno tras otro (misma lógica que el backend)
export function periodosDelCarrito(items, inicio) {
  const periodos = []
  let desde = inicio
  items.forEach(({ plan, cantidad }) => {
    for (let i = 0; i < cantidad; i++) {
      const hasta = sumarDias(sumarMeses(desde, plan.duracionMeses), -1)
      periodos.push({ plan, desde, hasta })
      desde = sumarDias(hasta, 1)
    }
  })
  return periodos
}
