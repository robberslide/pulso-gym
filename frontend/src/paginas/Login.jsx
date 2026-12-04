import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useSesion, inicioSegunRol } from '../contexto/Sesion.jsx'
import { mensajeDeError } from '../api/cliente.js'

export default function Login() {
  const { usuario, iniciarSesion } = useSesion()
  const navegar = useNavigate()
  const [nombreUsuario, setNombreUsuario] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(false)

  if (usuario) return <Navigate to={inicioSegunRol(usuario)} replace />

  const enviar = async (e) => {
    e.preventDefault()
    if (!nombreUsuario.trim() || !password) {
      setError('Ingrese su usuario y contraseña')
      return
    }
    setCargando(true)
    setError('')
    try {
      const sesion = await iniciarSesion(nombreUsuario.trim(), password)
      navegar(inicioSegunRol(sesion), { replace: true })
    } catch (err) {
      setError(mensajeDeError(err))
    } finally {
      setCargando(false)
    }
  }

  return (
    <div className="login-fondo">
      <div className="login-caja">
        <div className="text-center mb-4">
          <i className="bi bi-heart-pulse-fill marca-acento login-icono" />
          <div className="marca mt-2">PULSO<span className="marca-acento">GYM</span></div>
          <p className="texto-suave mb-0">Ingresa a tu cuenta</p>
        </div>

        <form onSubmit={enviar} noValidate>
          <label htmlFor="usuario" className="form-label">Usuario o email</label>
          <div className="campo-icono mb-3">
            <i className="bi bi-person" />
            <input id="usuario" className="form-control" autoComplete="username" value={nombreUsuario}
              onChange={(e) => setNombreUsuario(e.target.value)} placeholder="tu@email.cl" />
          </div>

          <label htmlFor="password" className="form-label">Contraseña</label>
          <div className="campo-icono mb-3">
            <i className="bi bi-lock" />
            <input id="password" type="password" className="form-control" autoComplete="current-password" value={password}
              onChange={(e) => setPassword(e.target.value)} placeholder="••••••" />
          </div>

          {error && <div className="alerta-gym mb-3" role="alert"><i className="bi bi-exclamation-circle me-2" />{error}</div>}

          <button type="submit" className="btn btn-acento w-100 py-2" disabled={cargando}>
            {cargando ? <span className="spinner-border spinner-border-sm" /> : 'Iniciar sesión'}
          </button>
        </form>

        <p className="text-center mt-3 mb-0 texto-suave">
          ¿Eres nuevo? <Link to="/registro" className="enlace-acento">Crea tu cuenta y contrata un plan</Link>
        </p>

        <div className="login-demo">
          <strong>Usuarios de prueba</strong>
          <span>Admin: <code>admin</code> / <code>admin123</code></span>
          <span>Recepción: <code>recepcion</code> / <code>recep123</code></span>
          <span>Cliente: <code>ana.rojas@mail.cl</code> / <code>cliente123</code></span>
        </div>
      </div>
    </div>
  )
}
