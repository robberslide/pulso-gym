import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import PaginaCrud from '../componentes/PaginaCrud.jsx'
import { ProveedorNotificaciones } from '../componentes/Notificaciones.jsx'
import { ProveedorSesion } from '../contexto/Sesion.jsx'

const ADMIN = { id: 1, nombreUsuario: 'admin', nombre: 'Administrador', rol: 'ADMIN' }
const RECEPCION = { id: 2, nombreUsuario: 'recepcion', nombre: 'Recepción', rol: 'RECEPCION' }

// Servicios simulados: no se llama a la API real
const socioServicio = { listar: vi.fn() }
const pagoServicio = { listar: vi.fn(), crear: vi.fn(), actualizar: vi.fn(), eliminar: vi.fn() }

const PAGOS = [
  { id: 1, monto: 29990, metodo: 'DEBITO', socio: { id: 1, nombre: 'Ana' } },
  { id: 2, monto: 15000, metodo: 'EFECTIVO', socio: { id: 2, nombre: 'Diego' } },
]

const campos = [
  { nombre: 'socio', etiqueta: 'Socio', tipo: 'relacion', servicio: socioServicio, textoOpcion: (s) => s.nombre, requerido: true },
  { nombre: 'monto', etiqueta: 'Monto', tipo: 'number', requerido: true },
  { nombre: 'metodo', etiqueta: 'Método', requerido: true },
]
const columnas = [
  { titulo: 'Socio', valor: (p) => p.socio.nombre },
  { titulo: 'Monto', valor: (p) => p.monto },
]

function renderPagina(sesion = ADMIN, extra = {}) {
  return render(
    <ProveedorSesion sesionInicial={sesion}>
    <ProveedorNotificaciones>
      <PaginaCrud
        titulo="Pagos"
        singular="Pago"
        icono="bi-cash"
        descripcion="Pagos de prueba"
        servicio={pagoServicio}
        columnas={columnas}
        campos={campos}
        textoBusqueda={(p) => p.socio.nombre}
        nombreRegistro={(p) => `pago ${p.id}`}
        {...extra}
      />
    </ProveedorNotificaciones>
    </ProveedorSesion>
  )
}

describe('componentes/PaginaCrud', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    pagoServicio.listar.mockResolvedValue(PAGOS)
    socioServicio.listar.mockResolvedValue([{ id: 1, nombre: 'Ana' }, { id: 2, nombre: 'Diego' }])
  })

  it('LEER: lista los registros que entrega el servicio', async () => {
    renderPagina()
    expect(await screen.findByText('Ana')).toBeInTheDocument()
    expect(screen.getByText('Diego')).toBeInTheDocument()
    expect(screen.getByText('2 registro(s)')).toBeInTheDocument()
  })

  it('muestra un mensaje si no puede conectarse con la API', async () => {
    pagoServicio.listar.mockRejectedValue(new Error('Network Error'))
    renderPagina()
    expect(await screen.findByText(/No se pudo conectar/)).toBeInTheDocument()
  })

  it('filtra la tabla con el buscador', async () => {
    const user = userEvent.setup()
    renderPagina()
    await screen.findByText('Ana')
    await user.type(screen.getByPlaceholderText('Buscar…'), 'die')
    expect(screen.queryByText('Ana')).not.toBeInTheDocument()
    expect(screen.getByText('Diego')).toBeInTheDocument()
  })

  it('no envía el formulario si faltan campos obligatorios', async () => {
    const user = userEvent.setup()
    renderPagina()
    await screen.findByText('Ana')
    await user.click(screen.getByRole('button', { name: /Nuevo pago/ }))
    await user.click(screen.getByRole('button', { name: /Guardar/ }))
    expect(screen.getAllByText('Este campo es obligatorio')).toHaveLength(3)
    expect(pagoServicio.crear).not.toHaveBeenCalled()
  })

  it('CREAR: envía el JSON que espera Spring Boot (relación como {id} y número)', async () => {
    const user = userEvent.setup()
    pagoServicio.crear.mockResolvedValue({ id: 3 })
    renderPagina()
    await screen.findByText('Ana')

    await user.click(screen.getByRole('button', { name: /Nuevo pago/ }))
    const modal = screen.getByText('Nuevo pago', { selector: 'h4' }).closest('.modal-caja')
    await within(modal).findByRole('option', { name: 'Diego' })
    await user.selectOptions(within(modal).getByLabelText(/Socio/), '2')
    await user.type(within(modal).getByLabelText(/Monto/), '20000')
    await user.type(within(modal).getByLabelText(/Método/), '  CREDITO ')
    await user.click(within(modal).getByRole('button', { name: /Guardar/ }))

    await waitFor(() =>
      expect(pagoServicio.crear).toHaveBeenCalledWith({ socio: { id: 2 }, monto: 20000, metodo: 'CREDITO' })
    )
    expect(await screen.findByText('Pago creado correctamente')).toBeInTheDocument()
    expect(pagoServicio.listar).toHaveBeenCalledTimes(2) // recarga la tabla
  })

  it('muestra bajo cada campo los errores de validación del backend', async () => {
    const user = userEvent.setup()
    pagoServicio.crear.mockRejectedValue({
      response: { status: 400, data: { mensaje: 'Hay datos inválidos en el formulario', errores: { monto: 'El monto debe ser mayor a 0' } } },
    })
    renderPagina()
    await screen.findByText('Ana')
    await user.click(screen.getByRole('button', { name: /Nuevo pago/ }))
    await screen.findByRole('option', { name: 'Ana' })
    await user.selectOptions(screen.getByLabelText(/Socio/), '1')
    await user.type(screen.getByLabelText(/Monto/), '0')
    await user.type(screen.getByLabelText(/Método/), 'DEBITO')
    await user.click(screen.getByRole('button', { name: /Guardar/ }))

    expect(await screen.findByText('El monto debe ser mayor a 0')).toBeInTheDocument()
    expect(screen.getByText('Hay datos inválidos en el formulario')).toBeInTheDocument()
  })

  it('ACTUALIZAR: carga los datos del registro y llama a actualizar con su id', async () => {
    const user = userEvent.setup()
    pagoServicio.actualizar.mockResolvedValue({})
    renderPagina()
    await screen.findByText('Ana')

    await user.click(screen.getAllByTitle('Editar')[0])
    const monto = screen.getByLabelText(/Monto/)
    expect(monto).toHaveValue(29990)
    await user.clear(monto)
    await user.type(monto, '31990')
    await user.click(screen.getByRole('button', { name: /Guardar/ }))

    await waitFor(() =>
      expect(pagoServicio.actualizar).toHaveBeenCalledWith(1, { socio: { id: 1 }, monto: 31990, metodo: 'DEBITO' })
    )
    expect(await screen.findByText('Pago actualizado correctamente')).toBeInTheDocument()
  })

  it('ELIMINAR: pide confirmación y luego llama a eliminar', async () => {
    const user = userEvent.setup()
    pagoServicio.eliminar.mockResolvedValue({})
    renderPagina()
    await screen.findByText('Ana')

    await user.click(screen.getAllByTitle('Eliminar')[1])
    expect(screen.getByText(/Se eliminará "pago 2"/)).toBeInTheDocument()
    await user.click(screen.getByRole('button', { name: 'Sí, eliminar' }))

    await waitFor(() => expect(pagoServicio.eliminar).toHaveBeenCalledWith(2))
    expect(await screen.findByText('Pago eliminado')).toBeInTheDocument()
  })

  it('ELIMINAR: cancelar no borra nada', async () => {
    const user = userEvent.setup()
    renderPagina()
    await screen.findByText('Ana')
    await user.click(screen.getAllByTitle('Eliminar')[0])
    await user.click(screen.getByRole('button', { name: 'Cancelar' }))
    expect(pagoServicio.eliminar).not.toHaveBeenCalled()
  })

  it('muestra el error 409 cuando el registro tiene datos asociados', async () => {
    const user = userEvent.setup()
    pagoServicio.eliminar.mockRejectedValue({
      response: { status: 409, data: { mensaje: 'No se puede eliminar porque tiene registros asociados' } },
    })
    renderPagina()
    await screen.findByText('Ana')
    await user.click(screen.getAllByTitle('Eliminar')[0])
    await user.click(screen.getByRole('button', { name: 'Sí, eliminar' }))
    expect(await screen.findByText(/tiene registros asociados/)).toBeInTheDocument()
  })

  it('ROLES: recepción puede editar pero no ve el botón eliminar', async () => {
    renderPagina(RECEPCION)
    await screen.findByText('Ana')
    expect(screen.getAllByTitle('Editar')).toHaveLength(2)
    expect(screen.queryByTitle('Eliminar')).not.toBeInTheDocument()
  })

  it('con puedeCrear={false} no muestra el botón Nuevo (ej: Pedidos)', async () => {
    renderPagina(ADMIN, { puedeCrear: false })
    await screen.findByText('Ana')
    expect(screen.queryByRole('button', { name: /Nuevo pago/ })).not.toBeInTheDocument()
    expect(screen.getAllByTitle('Editar')).toHaveLength(2)
  })
})
