import { Navigate } from 'react-router-dom'
import { useSesion, inicioSegunRol } from '../contexto/Sesion.jsx'

/*
  Sin sesión → login.
  roles: lista de roles permitidos (ej: ['CLIENTE']); otro rol vuelve a su propio inicio.
  soloAdmin: atajo para páginas exclusivas del administrador.
*/
export default function RutaProtegida({ children, roles, soloAdmin = false }) {
  const { usuario } = useSesion()
  if (!usuario) return <Navigate to="/login" replace />
  const permitidos = soloAdmin ? ['ADMIN'] : roles
  if (permitidos && !permitidos.includes(usuario.rol)) {
    return <Navigate to={inicioSegunRol(usuario)} replace />
  }
  return children
}
