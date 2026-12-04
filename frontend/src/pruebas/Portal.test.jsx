import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Routes, Route } from 'react-router-dom'
import { ProveedorSesion } from '../contexto/Sesion.jsx'
import { ProveedorNotificaciones } from '../componentes/Notificaciones.jsx'
import PortalPlanes from '../paginas/portal/PortalPlanes.jsx'
import PortalClases from '../paginas/portal/PortalClases.jsx'
import PortalInicio from '../paginas/portal/PortalInicio.jsx'
import PortalCarrito from '../paginas/portal/PortalCarrito.jsx'
import { ProveedorCarrito } from '../contexto/Carrito.jsx'
import portalServicio from '../servicios/portalServicio.js'
import planServicio from '../servicios/planServicio.js'
import claseServicio from '../servicios/claseServicio.js'
import { aIso, proximasFechas } from '../utils/fechas.js'

vi.mock('../servicios/portalServicio.js', () => ({
  default: {
    membresias: vi.fn(), reservas: vi.fn(), asistencias: vi.fn(), contratar: vi.fn(),
    reservar: vi.fn(), cancelarReserva: vi.fn(), cupos: vi.fn(), comprar: vi.fn(),
  },
}))
vi.mock('../servicios/planServicio.js', () => ({ default: { listar: vi.fn() } }))
vi.mock('../servicios/claseServicio.js', () => ({ default: { listar: vi.fn() } }))

const CLIENTE = { id: 3, nombreUsuario: 'ana@mail.cl', nombre: 'Ana Rojas', rol: 'CLIENTE', socioId: 1 }
const FUTURO = <p>Página de destino</p>

const enDias = (n) => {
  const d = new Date()
  d.setDate(d.getDate() + n)
  return aIso(d)
}

const BASICO = { id: 1, nombre: 'Básico', descripcion: 'Sala', precioMensual: 19990, duracionMeses: 1, incluyeClases: false }
const FULL = { id: 2, nombre: 'Full', descripcion: 'Todo', precioMensual: 29990, duracionMeses: 1, incluyeClases: true }
const ANUAL = { id: 3, nombre: 'Anual Full', descripcion: 'Un año', precioMensual: 24990, duracionMeses: 12, incluyeClases: true }

const membresiaFull = (fin = enDias(20)) => ({ id: 10, plan: FULL, estado: 'ACTIVA', fechaInicio: enDias(-10), fechaFin: fin })

function renderPortal(elemento, ruta = '/portal/x') {
  return render(
    <ProveedorSesion sesionInicial={CLIENTE}>
      <ProveedorNotificaciones>
        <ProveedorCarrito socioId={1}>
        <MemoryRouter initialEntries={[ruta]} future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
          <Routes>
            <Route path="/portal/x" element={elemento} />
            <Route path="/portal" element={FUTURO} />
          </Routes>
        </MemoryRouter>
        </ProveedorCarrito>
      </ProveedorNotificaciones>
    </ProveedorSesion>
  )
}

beforeEach(() => {
  vi.clearAllMocks()
  localStorage.clear()
  planServicio.listar.mockResolvedValue([BASICO, FULL, ANUAL])
  portalServicio.reservas.mockResolvedValue([])
  portalServicio.asistencias.mockResolvedValue([])
})

describe('Portal - Planes', () => {
  it('muestra los planes con su precio y botón para agregar al carrito', async () => {
    portalServicio.membresias.mockResolvedValue([])
    renderPortal(<PortalPlanes />)
    expect(await screen.findByText('Anual Full')).toBeInTheDocument()
    expect(screen.getAllByRole('button', { name: /Agregar al carrito/ })).toHaveLength(3)
  })

  it('agregar dos veces el mismo plan suma la cantidad y guarda el carrito', async () => {
    const user = userEvent.setup()
    portalServicio.membresias.mockResolvedValue([])
    renderPortal(<PortalPlanes />)

    await screen.findByText('Anual Full')
    const botonFull = screen.getAllByRole('button', { name: /Agregar al carrito/ })[1]
    await user.click(botonFull)
    await user.click(botonFull)

    expect(screen.getByText('En tu carrito: 2')).toBeInTheDocument()
    expect(screen.getByText(/2 plan\(es\)/)).toBeInTheDocument()
    const guardado = JSON.parse(localStorage.getItem('pulsogym_carrito_1'))
    expect(guardado).toEqual([{ plan: FULL, cantidad: 2 }])
  })

  it('con plan vigente el botón dice Renovar', async () => {
    portalServicio.membresias.mockResolvedValue([membresiaFull()])
    renderPortal(<PortalPlanes />)
    expect(await screen.findByRole('button', { name: /Renovar/ })).toBeInTheDocument()
  })
})

describe('Portal - Carrito', () => {
  const conCarrito = (items) => localStorage.setItem('pulsogym_carrito_1', JSON.stringify(items))

  it('vacío invita a ver los planes', () => {
    portalServicio.membresias.mockResolvedValue([])
    renderPortal(<PortalCarrito />)
    expect(screen.getByText('Tu carrito está vacío.')).toBeInTheDocument()
  })

  it('calcula el total y cambia cantidades', async () => {
    const user = userEvent.setup()
    portalServicio.membresias.mockResolvedValue([])
    conCarrito([{ plan: FULL, cantidad: 1 }, { plan: ANUAL, cantidad: 1 }])
    renderPortal(<PortalCarrito />)

    expect(screen.getByRole('button', { name: /Pagar \$329\.870/ })).toBeInTheDocument() // 29.990 + 299.880
    await user.click(within(screen.getByLabelText('Cantidad de Full')).getByLabelText('Sumar'))
    expect(screen.getByRole('button', { name: /Pagar \$359\.860/ })).toBeInTheDocument()
  })

  it('muestra cómo quedarán las membresías, una después de otra', async () => {
    portalServicio.membresias.mockResolvedValue([])
    conCarrito([{ plan: FULL, cantidad: 2 }])
    renderPortal(<PortalCarrito />)
    expect(await screen.findByText('Así quedarán tus membresías')).toBeInTheDocument()
    expect(screen.getAllByText('Full', { selector: '.lista-simple span' })).toHaveLength(2)
  })

  it('quita un plan del carrito', async () => {
    const user = userEvent.setup()
    portalServicio.membresias.mockResolvedValue([])
    conCarrito([{ plan: FULL, cantidad: 1 }, { plan: ANUAL, cantidad: 1 }])
    renderPortal(<PortalCarrito />)
    await user.click(screen.getByTitle('Quitar Anual Full'))
    expect(screen.getByRole('button', { name: /Pagar \$29\.990/ })).toBeInTheDocument()
  })

  it('al pagar envía los ítems y el método, vacía el carrito y vuelve al inicio', async () => {
    const user = userEvent.setup()
    portalServicio.membresias.mockResolvedValue([])
    portalServicio.comprar.mockResolvedValue({ id: 15 })
    conCarrito([{ plan: FULL, cantidad: 2 }, { plan: ANUAL, cantidad: 1 }])
    renderPortal(<PortalCarrito />)

    await user.click(screen.getByRole('button', { name: /Crédito/ }))
    await user.click(screen.getByRole('button', { name: /Pagar/ }))

    await waitFor(() =>
      expect(portalServicio.comprar).toHaveBeenCalledWith(1, [{ planId: 2, cantidad: 2 }, { planId: 3, cantidad: 1 }], 'CREDITO')
    )
    expect(await screen.findByText('Página de destino')).toBeInTheDocument()
    expect(JSON.parse(localStorage.getItem('pulsogym_carrito_1'))).toEqual([])
  })

  it('si el pago falla mantiene el carrito y muestra el error', async () => {
    const user = userEvent.setup()
    portalServicio.membresias.mockResolvedValue([])
    portalServicio.comprar.mockRejectedValue({ response: { status: 404, data: { mensaje: 'Plan con id 2 no existe' } } })
    conCarrito([{ plan: FULL, cantidad: 1 }])
    renderPortal(<PortalCarrito />)

    await user.click(screen.getByRole('button', { name: /Pagar/ }))
    expect(await screen.findByText('Plan con id 2 no existe')).toBeInTheDocument()
    expect(JSON.parse(localStorage.getItem('pulsogym_carrito_1'))).toHaveLength(1)
  })
})

describe('Portal - Clases', () => {
  const lunesHoy = proximasFechas('LUNES', 1)[0]
  const SPINNING = { id: 5, nombre: 'Spinning', diaSemana: 'LUNES', horaInicio: '19:00:00', cupoMaximo: 20, entrenador: { nombre: 'Valeria', apellido: 'Díaz' } }

  beforeEach(() => {
    claseServicio.listar.mockResolvedValue([SPINNING])
    portalServicio.cupos.mockResolvedValue(12)
  })

  it('reserva una clase en la próxima fecha disponible mostrando los cupos', async () => {
    const user = userEvent.setup()
    portalServicio.membresias.mockResolvedValue([membresiaFull()])
    portalServicio.reservar.mockResolvedValue({ id: 50 })
    renderPortal(<PortalClases />)

    await user.click(await screen.findByRole('button', { name: 'Reservar' }))
    expect(await screen.findByText('12 de 20 cupos disponibles')).toBeInTheDocument()
    await user.click(screen.getByRole('button', { name: 'Confirmar reserva' }))

    await waitFor(() => expect(portalServicio.reservar).toHaveBeenCalledWith(1, 5, lunesHoy))
    expect(portalServicio.cupos).toHaveBeenCalledWith(5, lunesHoy)
  })

  it('no deja confirmar si la clase no tiene cupos', async () => {
    const user = userEvent.setup()
    portalServicio.membresias.mockResolvedValue([membresiaFull()])
    portalServicio.cupos.mockResolvedValue(0)
    renderPortal(<PortalClases />)

    await user.click(await screen.findByRole('button', { name: 'Reservar' }))
    expect(await screen.findByText('0 de 20 cupos disponibles')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Confirmar reserva' })).toBeDisabled()
  })

  it('avisa si el plan no incluye clases grupales', async () => {
    portalServicio.membresias.mockResolvedValue([{ ...membresiaFull(), plan: BASICO }])
    renderPortal(<PortalClases />)
    expect(await screen.findByText(/no incluye clases grupales/)).toBeInTheDocument()
  })

  it('cancela una reserva propia', async () => {
    const user = userEvent.setup()
    portalServicio.membresias.mockResolvedValue([membresiaFull()])
    portalServicio.reservas.mockResolvedValue([{ id: 77, estado: 'CONFIRMADA', fecha: enDias(2), clase: SPINNING }])
    portalServicio.cancelarReserva.mockResolvedValue({})
    renderPortal(<PortalClases />)

    await user.click(await screen.findByRole('button', { name: 'Cancelar' }))
    await user.click(screen.getByRole('button', { name: 'Sí, cancelar' }))
    await waitFor(() => expect(portalServicio.cancelarReserva).toHaveBeenCalledWith(1, 77))
  })
})

describe('Portal - Inicio', () => {
  it('muestra el plan vigente y los días que quedan', async () => {
    portalServicio.membresias.mockResolvedValue([membresiaFull(enDias(20))])
    renderPortal(<PortalInicio />)
    expect(await screen.findByText('Full')).toBeInTheDocument()
    expect(screen.getByText('quedan 20 día(s)')).toBeInTheDocument()
  })

  it('sin plan invita a contratar uno', async () => {
    portalServicio.membresias.mockResolvedValue([])
    renderPortal(<PortalInicio />)
    expect(await screen.findByText('Sin plan activo')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Ver planes' })).toBeInTheDocument()
  })
})
