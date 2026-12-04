import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Routes, Route } from 'react-router-dom'
import Login from '../paginas/Login.jsx'
import RutaProtegida from '../componentes/RutaProtegida.jsx'
import { ProveedorSesion } from '../contexto/Sesion.jsx'
import authServicio from '../servicios/authServicio.js'

vi.mock('../servicios/authServicio.js', () => ({ default: { login: vi.fn() } }))

// Mini app con las mismas reglas de rutas que App.jsx
function renderApp(ruta, sesion = null) {
  return render(
    <ProveedorSesion sesionInicial={sesion}>
      <MemoryRouter initialEntries={[ruta]} future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/" element={<RutaProtegida><p>Panel principal</p></RutaProtegida>} />
          <Route path="/usuarios" element={<RutaProtegida soloAdmin><p>Gestión de usuarios</p></RutaProtegida>} />
          <Route path="/panel" element={<RutaProtegida roles={['ADMIN', 'RECEPCION']}><p>Panel administrativo</p></RutaProtegida>} />
          <Route path="/portal" element={<RutaProtegida roles={['CLIENTE']}><p>Portal del cliente</p></RutaProtegida>} />
        </Routes>
      </MemoryRouter>
    </ProveedorSesion>
  )
}

describe('Login y rutas protegidas', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    localStorage.clear()
  })

  it('sin sesión, una ruta protegida redirige al login', () => {
    renderApp('/')
    expect(screen.getByRole('button', { name: 'Iniciar sesión' })).toBeInTheDocument()
    expect(screen.queryByText('Panel principal')).not.toBeInTheDocument()
  })

  it('pide usuario y contraseña antes de llamar a la API', async () => {
    const user = userEvent.setup()
    renderApp('/login')
    await user.click(screen.getByRole('button', { name: 'Iniciar sesión' }))
    expect(screen.getByRole('alert')).toHaveTextContent('Ingrese su usuario y contraseña')
    expect(authServicio.login).not.toHaveBeenCalled()
  })

  it('con credenciales correctas entra al panel y guarda la sesión', async () => {
    const user = userEvent.setup()
    authServicio.login.mockResolvedValue({ id: 1, nombreUsuario: 'admin', nombre: 'Administrador', rol: 'ADMIN' })
    renderApp('/login')

    await user.type(screen.getByLabelText('Usuario o email'), 'admin')
    await user.type(screen.getByLabelText('Contraseña'), 'admin123')
    await user.click(screen.getByRole('button', { name: 'Iniciar sesión' }))

    expect(await screen.findByText('Panel principal')).toBeInTheDocument()
    expect(authServicio.login).toHaveBeenCalledWith('admin', 'admin123')
    expect(JSON.parse(localStorage.getItem('pulsogym_sesion')).rol).toBe('ADMIN')
  })

  it('con credenciales incorrectas muestra el mensaje del backend', async () => {
    const user = userEvent.setup()
    authServicio.login.mockRejectedValue({ response: { status: 401, data: { mensaje: 'Usuario o contraseña incorrectos' } } })
    renderApp('/login')

    await user.type(screen.getByLabelText('Usuario o email'), 'admin')
    await user.type(screen.getByLabelText('Contraseña'), 'mala')
    await user.click(screen.getByRole('button', { name: 'Iniciar sesión' }))

    await waitFor(() => expect(screen.getByRole('alert')).toHaveTextContent('Usuario o contraseña incorrectos'))
    expect(screen.queryByText('Panel principal')).not.toBeInTheDocument()
  })

  it('recepción no puede entrar a la gestión de usuarios', () => {
    renderApp('/usuarios', { id: 2, nombreUsuario: 'recepcion', nombre: 'Recepción', rol: 'RECEPCION' })
    expect(screen.getByText('Panel principal')).toBeInTheDocument()
    expect(screen.queryByText('Gestión de usuarios')).not.toBeInTheDocument()
  })

  it('el administrador sí puede entrar a la gestión de usuarios', () => {
    renderApp('/usuarios', { id: 1, nombreUsuario: 'admin', nombre: 'Administrador', rol: 'ADMIN' })
    expect(screen.getByText('Gestión de usuarios')).toBeInTheDocument()
  })

  it('un CLIENTE que inicia sesión entra a su portal', async () => {
    const user = userEvent.setup()
    authServicio.login.mockResolvedValue({ id: 3, nombreUsuario: 'ana@mail.cl', nombre: 'Ana Rojas', rol: 'CLIENTE', socioId: 1 })
    renderApp('/login')
    await user.type(screen.getByLabelText('Usuario o email'), 'ana@mail.cl')
    await user.type(screen.getByLabelText('Contraseña'), 'cliente123')
    await user.click(screen.getByRole('button', { name: 'Iniciar sesión' }))
    expect(await screen.findByText('Portal del cliente')).toBeInTheDocument()
  })

  it('un CLIENTE no puede entrar al panel administrativo', () => {
    renderApp('/panel', { id: 3, nombreUsuario: 'ana@mail.cl', nombre: 'Ana', rol: 'CLIENTE', socioId: 1 })
    expect(screen.getByText('Portal del cliente')).toBeInTheDocument()
    expect(screen.queryByText('Panel administrativo')).not.toBeInTheDocument()
  })

  it('recepción no puede entrar al portal del cliente', () => {
    renderApp('/portal', { id: 2, nombreUsuario: 'recepcion', nombre: 'Recepción', rol: 'RECEPCION' })
    expect(screen.getByText('Panel principal')).toBeInTheDocument()
  })
})
