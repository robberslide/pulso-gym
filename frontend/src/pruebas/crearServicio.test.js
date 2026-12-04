import { describe, it, expect, vi, beforeEach } from 'vitest'
import cliente from '../api/cliente.js'
import crearServicio from '../servicios/crearServicio.js'

// Se reemplazan las llamadas HTTP reales de Axios por funciones simuladas
vi.mock('../api/cliente.js', () => ({
  default: { get: vi.fn(), post: vi.fn(), put: vi.fn(), delete: vi.fn() },
}))

describe('servicios/crearServicio', () => {
  const servicio = crearServicio('socios')

  beforeEach(() => vi.clearAllMocks())

  it('listar hace GET /socios y devuelve los datos', async () => {
    cliente.get.mockResolvedValue({ data: [{ id: 1 }] })
    await expect(servicio.listar()).resolves.toEqual([{ id: 1 }])
    expect(cliente.get).toHaveBeenCalledWith('/socios')
  })

  it('obtener hace GET /socios/{id}', async () => {
    cliente.get.mockResolvedValue({ data: { id: 3 } })
    await expect(servicio.obtener(3)).resolves.toEqual({ id: 3 })
    expect(cliente.get).toHaveBeenCalledWith('/socios/3')
  })

  it('crear hace POST /socios con el cuerpo', async () => {
    const nuevo = { nombre: 'Ana' }
    cliente.post.mockResolvedValue({ data: { id: 1, ...nuevo } })
    await expect(servicio.crear(nuevo)).resolves.toEqual({ id: 1, nombre: 'Ana' })
    expect(cliente.post).toHaveBeenCalledWith('/socios', nuevo)
  })

  it('actualizar hace PUT /socios/{id}', async () => {
    cliente.put.mockResolvedValue({ data: { id: 1, nombre: 'Ana María' } })
    await servicio.actualizar(1, { nombre: 'Ana María' })
    expect(cliente.put).toHaveBeenCalledWith('/socios/1', { nombre: 'Ana María' })
  })

  it('eliminar hace DELETE /socios/{id}', async () => {
    cliente.delete.mockResolvedValue({ status: 204 })
    await servicio.eliminar(1)
    expect(cliente.delete).toHaveBeenCalledWith('/socios/1')
  })

  it('propaga el error si la API falla', async () => {
    cliente.get.mockRejectedValue(new Error('Network Error'))
    await expect(servicio.listar()).rejects.toThrow('Network Error')
  })
})
