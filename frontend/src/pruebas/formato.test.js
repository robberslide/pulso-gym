import { describe, it, expect } from 'vitest'
import { formatoPeso, formatoFecha, formatoHora, nombreCompleto, capitalizar } from '../utils/formato.js'

describe('utils/formato', () => {
  it('formatea montos en pesos chilenos', () => {
    expect(formatoPeso(29990)).toMatch(/\$\s?29\.990/)
    expect(formatoPeso(null)).toBe('—')
  })

  it('convierte fechas ISO a dd-mm-aaaa', () => {
    expect(formatoFecha('2026-12-03')).toBe('03-12-2026')
    expect(formatoFecha(null)).toBe('—')
  })

  it('muestra la hora sin segundos', () => {
    expect(formatoHora('18:55:00')).toBe('18:55')
    expect(formatoHora(undefined)).toBe('—')
  })

  it('arma el nombre completo de una persona', () => {
    expect(nombreCompleto({ nombre: 'Ana', apellido: 'Rojas' })).toBe('Ana Rojas')
    expect(nombreCompleto(null)).toBe('—')
  })

  it('capitaliza textos en mayúsculas', () => {
    expect(capitalizar('MIERCOLES')).toBe('Miercoles')
    expect(capitalizar('')).toBe('—')
  })
})

describe('utils/formato - nombreDia', async () => {
  const { nombreDia } = await import('../utils/formato.js')
  it('muestra los días con tilde', () => {
    expect(nombreDia('MIERCOLES')).toBe('Miércoles')
    expect(nombreDia('SABADO')).toBe('Sábado')
    expect(nombreDia('LUNES')).toBe('Lunes')
  })
})

describe('utils/formato - nombreMetodo', async () => {
  const { nombreMetodo } = await import('../utils/formato.js')
  it('muestra los métodos de pago con tilde', () => {
    expect(nombreMetodo('CREDITO')).toBe('Crédito')
    expect(nombreMetodo('TRANSFERENCIA')).toBe('Transferencia')
  })
})
