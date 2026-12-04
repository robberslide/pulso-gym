import { describe, it, expect } from 'vitest'
import { aIso, diasEntre, membresiaActual, membresiaProgramada, proximasFechas } from '../utils/fechas.js'

describe('utils/fechas', () => {
  // Miércoles 2 de diciembre de 2026
  const desde = new Date(2026, 11, 2)

  it('calcula las próximas fechas de un día de la semana (incluye hoy)', () => {
    expect(proximasFechas('MIERCOLES', 3, 30, desde)).toEqual(['2026-12-02', '2026-12-09', '2026-12-16'])
    expect(proximasFechas('VIERNES', 2, 30, desde)).toEqual(['2026-12-04', '2026-12-11'])
  })

  it('no ofrece fechas más allá del máximo de días', () => {
    expect(proximasFechas('LUNES', 10, 14, desde)).toEqual(['2026-12-07', '2026-12-14'])
  })

  it('formatea fechas locales sin desfase de zona horaria', () => {
    expect(aIso(new Date(2026, 0, 5))).toBe('2026-01-05')
  })

  it('cuenta los días entre dos fechas', () => {
    expect(diasEntre('2026-12-01', '2026-12-31')).toBe(30)
  })

  const membresias = [
    { id: 1, estado: 'VENCIDA', fechaInicio: '2026-10-01', fechaFin: '2026-10-31' },
    { id: 2, estado: 'ACTIVA', fechaInicio: '2026-11-20', fechaFin: '2026-12-19' },
    { id: 3, estado: 'ACTIVA', fechaInicio: '2026-12-20', fechaFin: '2027-01-19' },
  ]

  it('encuentra la membresía que cubre hoy', () => {
    expect(membresiaActual(membresias, '2026-12-02').id).toBe(2)
    expect(membresiaActual(membresias, '2026-11-01')).toBeNull()
  })

  it('encuentra la renovación programada a futuro', () => {
    expect(membresiaProgramada(membresias, '2026-12-02').id).toBe(3)
  })
})

describe('utils/fechas - fechaLarga', async () => {
  const { fechaLarga } = await import('../utils/fechas.js')
  it('escribe la fecha en español con mayúscula solo al inicio', () => {
    expect(fechaLarga('2026-12-07')).toMatch(/^Lunes, 7 de diciembre$/)
  })
})

describe('utils/fechas - carrito', async () => {
  const { sumarMeses, inicioSiguiente, periodosDelCarrito } = await import('../utils/fechas.js')

  it('suma meses igual que Java (31 de enero + 1 mes = 28 de febrero)', () => {
    expect(sumarMeses('2027-01-31', 1)).toBe('2027-02-28')
    expect(sumarMeses('2026-12-03', 12)).toBe('2027-12-03')
  })

  it('la próxima membresía parte al día siguiente de la vigente más lejana', () => {
    const m = [{ estado: 'ACTIVA', fechaFin: '2026-12-20' }, { estado: 'ACTIVA', fechaFin: '2027-01-19' }]
    expect(inicioSiguiente(m, '2026-12-03')).toBe('2027-01-20')
    expect(inicioSiguiente([], '2026-12-03')).toBe('2026-12-03')
  })

  it('encadena los periodos de todos los planes del carrito', () => {
    const full = { duracionMeses: 1 }
    const anual = { duracionMeses: 12 }
    const periodos = periodosDelCarrito([{ plan: full, cantidad: 2 }, { plan: anual, cantidad: 1 }], '2026-12-03')
    expect(periodos.map((p) => [p.desde, p.hasta])).toEqual([
      ['2026-12-03', '2027-01-02'],
      ['2027-01-03', '2027-02-02'],
      ['2027-02-03', '2028-02-02'],
    ])
  })
})
