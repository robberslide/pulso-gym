import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useSesion, inicioSegunRol } from '../contexto/Sesion.jsx'
import { mensajeDeError } from '../api/cliente.js'

const CAMPOS = [
  { nombre: 'rut', etiqueta: 'RUT', placeholder: '12.345.678-9', requerido: true },
  { nombre: 'telefono', etiqueta: 'Teléfono', placeholder: '+569…' },
  { nombre: 'nombre', etiqueta: 'Nombre', requerido: true },
  { nombre: 'apellido', etiqueta: 'Apellido', requerido: true },
  { nombre: 'email', etiqueta: 'Email', tipo: 'email', requerido: true, ancho: 'completo' },
  { nombre: 'fechaNacimiento', etiqueta: 'Fecha de nacimiento', tipo: 'date' },
  { nombre: 'password', etiqueta: 'Contraseña', tipo: 'password', placeholder: 'Mínimo 6 caracteres', requerido: true },
  { nombre: 'confirmar', etiqueta: 'Repite la contraseña', tipo: 'password', requerido: true },
]

export default function Registro() {
  const { usuario, registrarse } = useSesion()
  const navegar = useNavigate()
  const [valores, setValores] = useState({})
  const [errores, setErrores] = useState({})
  const [error, setError] = useState('')
  const [enviando, setEnviando] = useState(false)

  // Si ya tiene sesión (y no es el registro que se está enviando), va a su inicio
  if (usuario && !enviando) return <Navigate to={inicioSegunRol(usuario)} replace />

  const cambiar = (nombre, valor) => {
    setValores((v) => ({ ...v, [nombre]: valor }))
    setErrores((e) => ({ ...e, [nombre]: undefined }))
  }

  const validar = () => {
    const errs = {}
    CAMPOS.forEach((c) => {
      if (c.requerido && !String(valores[c.nombre] ?? '').trim()) errs[c.nombre] = 'Este campo es obligatorio'
    })
    if (valores.password && valores.password.length < 6) errs.password = 'Mínimo 6 caracteres'
    if (valores.confirmar && valores.password !== valores.confirmar) errs.confirmar = 'Las contraseñas no coinciden'
    setErrores(errs)
    return Object.keys(errs).length === 0
  }

  const enviar = async (e) => {
    e.preventDefault()
    setError('')
    if (!validar()) return
    setEnviando(true)
    try {
      const { confirmar, ...datos } = valores
      Object.keys(datos).forEach((k) => {
        if (datos[k] === '') datos[k] = null
      })
      await registrarse(datos)
      // "enviando" se queda en true para que la redirección general no gane a esta
      navegar('/portal/planes', { replace: true })
    } catch (err) {
      if (err.response?.data?.errores) setErrores(err.response.data.errores)
      setError(mensajeDeError(err))
      setEnviando(false)
    }
  }

  return (
    <div className="login-fondo">
      <div className="login-caja registro-caja">
        <div className="text-center mb-4">
          <div className="marca">PULSO<span className="marca-acento">GYM</span></div>
          <h1 className="titulo-modal mt-2 mb-1">Crea tu cuenta</h1>
          <p className="texto-suave mb-0">Regístrate y contrata tu plan en minutos</p>
        </div>

        <form onSubmit={enviar} noValidate>
          <div className="row g-3">
            {CAMPOS.map((c) => (
              <div key={c.nombre} className={c.ancho === 'completo' ? 'col-12' : 'col-sm-6'}>
                <label htmlFor={`reg-${c.nombre}`} className="form-label">
                  {c.etiqueta} {c.requerido && <span className="marca-acento">*</span>}
                </label>
                <input
                  id={`reg-${c.nombre}`}
                  type={c.tipo || 'text'}
                  placeholder={c.placeholder}
                  className={`form-control ${errores[c.nombre] ? 'is-invalid' : ''}`}
                  value={valores[c.nombre] ?? ''}
                  onChange={(e) => cambiar(c.nombre, e.target.value)}
                />
                {errores[c.nombre] && <div className="invalid-feedback">{errores[c.nombre]}</div>}
              </div>
            ))}
          </div>

          {error && <div className="alerta-gym mt-3" role="alert"><i className="bi bi-exclamation-circle me-2" />{error}</div>}

          <button type="submit" className="btn btn-acento w-100 py-2 mt-4" disabled={enviando}>
            {enviando ? <span className="spinner-border spinner-border-sm" /> : 'Crear cuenta'}
          </button>
        </form>

        <p className="text-center mt-3 mb-0 texto-suave">
          ¿Ya tienes cuenta? <Link to="/login" className="enlace-acento">Inicia sesión</Link>
        </p>
      </div>
    </div>
  )
}
