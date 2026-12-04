import { createContext, useContext, useState } from 'react'
import authServicio from '../servicios/authServicio.js'

const CLAVE = 'pulsogym_sesion'

const ContextoSesion = createContext({ usuario: null, esAdmin: false })

function leerSesionGuardada() {
  try {
    return JSON.parse(localStorage.getItem(CLAVE))
  } catch {
    return null
  }
}

// Guarda quién inició sesión y lo comparte con toda la app
export function ProveedorSesion({ children, sesionInicial }) {
  const [usuario, setUsuario] = useState(() => sesionInicial ?? leerSesionGuardada())

  const guardar = (datos) => {
    setUsuario(datos)
    try {
      localStorage.setItem(CLAVE, JSON.stringify(datos))
    } catch {
      /* sin almacenamiento: la sesión dura hasta recargar */
    }
    return datos
  }

  const iniciarSesion = async (nombreUsuario, password) => guardar(await authServicio.login(nombreUsuario, password))

  // El cliente se registra y queda con la sesión iniciada
  const registrarse = async (datos) => guardar(await authServicio.registro(datos))

  // Ej: el cliente cambió su email (que es su usuario)
  const actualizarSesion = (cambios) => guardar({ ...usuario, ...cambios })

  const cerrarSesion = () => {
    setUsuario(null)
    try {
      localStorage.removeItem(CLAVE)
    } catch {
      /* nada que limpiar */
    }
  }

  const valor = {
    usuario,
    esAdmin: usuario?.rol === 'ADMIN',
    esCliente: usuario?.rol === 'CLIENTE',
    iniciarSesion,
    registrarse,
    actualizarSesion,
    cerrarSesion,
  }
  return <ContextoSesion.Provider value={valor}>{children}</ContextoSesion.Provider>
}

export const useSesion = () => useContext(ContextoSesion)

// Página de inicio según el rol
export const inicioSegunRol = (usuario) => (usuario?.rol === 'CLIENTE' ? '/portal' : '/')
