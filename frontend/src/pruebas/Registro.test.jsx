import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Routes, Route } from 'react-router-dom'
import Registro from '../paginas/Registro.jsx'
import { ProveedorSesion } from '../contexto/Sesion.jsx'
import authServicio from '../servicios/authServicio.js'

vi.mock('../servicios/authServicio.js', () => ({ default: { login: vi.fn(), registro: vi.fn() } }))

function renderRegistro() {
  return render(
    <ProveedorSesion sesionInicial={null}>
      <MemoryRouter initialEntries={['/registro']} future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
        <Routes>
          <Route path="/registro" element={<Registro />} />
          <Route path="/portal/planes" element={<p>Elige tu plan</p>} />
          <Route path="/portal" element={<p>Inicio del portal</p>} />
        </Routes>
      </MemoryRouter>
    </ProveedorSesion>
  )
}

async function llenar(user, cambios = {}) {
  const datos = { RUT: '11.111.111-1', Nombre: 'Luis', Apellido: 'Pérez', Email: 'luis@mail.cl', Contraseña: 'clave123', 'Repite la contraseña': 'clave123', ...cambios }
  for (const [etiqueta, valor] of Object.entries(datos)) {
    await user.type(screen.getByLabelText(new RegExp(`^${etiqueta}`)), valor)
  }
}

describe('paginas/Registro', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    localStorage.clear()
  })

  it('marca los campos obligatorios vacíos', async () => {
    const user = userEvent.setup()
    renderRegistro()
    await user.click(screen.getByRole('button', { name: 'Crear cuenta' }))
    expect(screen.getAllByText('Este campo es obligatorio').length).toBeGreaterThanOrEqual(6)
    expect(authServicio.registro).not.toHaveBeenCalled()
  })

  it('avisa si las contraseñas no coinciden', async () => {
    const user = userEvent.setup()
    renderRegistro()
    await llenar(user, { 'Repite la contraseña': 'otra123' })
    await user.click(screen.getByRole('button', { name: 'Crear cuenta' }))
    expect(screen.getByText('Las contraseñas no coinciden')).toBeInTheDocument()
    expect(authServicio.registro).not.toHaveBeenCalled()
  })

  it('crea la cuenta (sin enviar la confirmación) y lleva a elegir plan', async () => {
    const user = userEvent.setup()
    authServicio.registro.mockResolvedValue({ id: 9, nombreUsuario: 'luis@mail.cl', nombre: 'Luis Pérez', rol: 'CLIENTE', socioId: 4 })
    renderRegistro()
    await llenar(user)
    await user.click(screen.getByRole('button', { name: 'Crear cuenta' }))

    expect(await screen.findByText('Elige tu plan')).toBeInTheDocument()
    const enviado = authServicio.registro.mock.calls[0][0]
    expect(enviado).toMatchObject({ rut: '11.111.111-1', email: 'luis@mail.cl', password: 'clave123' })
    expect(enviado).not.toHaveProperty('confirmar')
  })

  it('muestra el error del backend si el RUT ya existe', async () => {
    const user = userEvent.setup()
    authServicio.registro.mockRejectedValue({ response: { status: 409, data: { mensaje: 'Ya existe un socio registrado con ese RUT' } } })
    renderRegistro()
    await llenar(user)
    await user.click(screen.getByRole('button', { name: 'Crear cuenta' }))
    expect(await screen.findByRole('alert')).toHaveTextContent('Ya existe un socio registrado con ese RUT')
  })
})
