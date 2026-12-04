import { useEffect, useState } from 'react'
import { useSesion } from '../../contexto/Sesion.jsx'
import { useNotificar } from '../../componentes/Notificaciones.jsx'
import portalServicio from '../../servicios/portalServicio.js'
import { mensajeDeError } from '../../api/cliente.js'
import { formatoFecha, nombreCompleto } from '../../utils/formato.js'

export default function PortalPerfil() {
  const { usuario, actualizarSesion } = useSesion()
  const notificar = useNotificar()
  const [socio, setSocio] = useState(null)
  const [contacto, setContacto] = useState({ email: '', telefono: '' })
  const [claves, setClaves] = useState({ actual: '', nueva: '', confirmar: '' })
  const [errorClave, setErrorClave] = useState('')
  const [guardando, setGuardando] = useState('')

  useEffect(() => {
    portalServicio.perfil(usuario.socioId).then((s) => {
      setSocio(s)
      setContacto({ email: s.email, telefono: s.telefono ?? '' })
    }).catch((e) => notificar(mensajeDeError(e), 'error'))
  }, [usuario.socioId, notificar])

  const guardarContacto = async (e) => {
    e.preventDefault()
    setGuardando('contacto')
    try {
      const s = await portalServicio.actualizarPerfil(usuario.socioId, { email: contacto.email, telefono: contacto.telefono || null })
      setSocio(s)
      actualizarSesion({ nombreUsuario: s.email })
      notificar('Datos actualizados')
    } catch (err) {
      notificar(err.response?.data?.errores ? Object.values(err.response.data.errores)[0] : mensajeDeError(err), 'error')
    } finally {
      setGuardando('')
    }
  }

  const guardarClave = async (e) => {
    e.preventDefault()
    setErrorClave('')
    if (claves.nueva.length < 6) return setErrorClave('La nueva contraseña debe tener al menos 6 caracteres')
    if (claves.nueva !== claves.confirmar) return setErrorClave('Las contraseñas no coinciden')
    setGuardando('clave')
    try {
      await portalServicio.cambiarPassword(usuario.socioId, claves.actual, claves.nueva)
      setClaves({ actual: '', nueva: '', confirmar: '' })
      notificar('Contraseña actualizada')
    } catch (err) {
      setErrorClave(mensajeDeError(err))
    } finally {
      setGuardando('')
    }
  }

  if (!socio) return <div className="estado-vacio"><span className="spinner-border marca-acento" /></div>

  return (
    <section>
      <h1 className="titulo-pagina mb-1">Mi perfil</h1>
      <p className="texto-suave mb-4">Revisa y actualiza tus datos.</p>

      <div className="row g-3">
        <div className="col-lg-6">
          <form className="tarjeta h-100" onSubmit={guardarContacto} noValidate>
            <div className="d-flex align-items-center gap-3 mb-4">
              <div className="avatar avatar-grande">{socio.nombre.charAt(0)}</div>
              <div>
                <h5 className="mb-0">{nombreCompleto(socio)}</h5>
                <span className="texto-suave small">RUT {socio.rut} · Nacimiento {formatoFecha(socio.fechaNacimiento)}</span>
              </div>
            </div>
            <label htmlFor="perfil-email" className="form-label">Email (también es tu usuario)</label>
            <input id="perfil-email" type="email" className="form-control mb-3" value={contacto.email}
              onChange={(e) => setContacto({ ...contacto, email: e.target.value })} />
            <label htmlFor="perfil-telefono" className="form-label">Teléfono</label>
            <input id="perfil-telefono" className="form-control mb-4" value={contacto.telefono}
              onChange={(e) => setContacto({ ...contacto, telefono: e.target.value })} />
            <button className="btn btn-acento" disabled={guardando === 'contacto'}>
              {guardando === 'contacto' ? <span className="spinner-border spinner-border-sm" /> : 'Guardar cambios'}
            </button>
          </form>
        </div>

        <div className="col-lg-6">
          <form className="tarjeta h-100" onSubmit={guardarClave} noValidate>
            <h5 className="mb-3"><i className="bi bi-lock marca-acento me-2" />Cambiar contraseña</h5>
            <label htmlFor="clave-actual" className="form-label">Contraseña actual</label>
            <input id="clave-actual" type="password" className="form-control mb-3" value={claves.actual}
              onChange={(e) => setClaves({ ...claves, actual: e.target.value })} />
            <label htmlFor="clave-nueva" className="form-label">Nueva contraseña</label>
            <input id="clave-nueva" type="password" className="form-control mb-3" value={claves.nueva}
              onChange={(e) => setClaves({ ...claves, nueva: e.target.value })} />
            <label htmlFor="clave-confirmar" className="form-label">Repite la nueva contraseña</label>
            <input id="clave-confirmar" type="password" className="form-control mb-3" value={claves.confirmar}
              onChange={(e) => setClaves({ ...claves, confirmar: e.target.value })} />
            {errorClave && <div className="alerta-gym mb-3" role="alert">{errorClave}</div>}
            <button className="btn btn-acento" disabled={guardando === 'clave'}>
              {guardando === 'clave' ? <span className="spinner-border spinner-border-sm" /> : 'Actualizar contraseña'}
            </button>
          </form>
        </div>
      </div>
    </section>
  )
}
