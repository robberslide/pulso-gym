import { describe, it, expect } from 'vitest'
import { mensajeDeError } from '../api/cliente.js'

describe('api/cliente - mensajeDeError', () => {
  it('avisa cuando el backend no responde', () => {
    expect(mensajeDeError(new Error('Network Error'))).toMatch(/No se pudo conectar/)
  })

  it('usa el mensaje que envía Spring Boot', () => {
    const error = { response: { status: 409, data: { mensaje: 'Ya existe un registro' } } }
    expect(mensajeDeError(error)).toBe('Ya existe un registro')
  })

  it('usa un mensaje genérico si la respuesta no trae mensaje', () => {
    expect(mensajeDeError({ response: { status: 500, data: {} } })).toBe('Ocurrió un error inesperado')
  })
})
