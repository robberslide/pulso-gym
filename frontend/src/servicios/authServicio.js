import cliente from '../api/cliente.js'

const authServicio = {
  // POST /api/auth/login → { id, nombreUsuario, nombre, rol, socioId }
  login: (nombreUsuario, password) =>
    cliente.post('/auth/login', { nombreUsuario, password }).then((r) => r.data),
  // POST /api/auth/registro → crea socio + cuenta de cliente y devuelve la sesión
  registro: (datos) => cliente.post('/auth/registro', datos).then((r) => r.data),
}

export default authServicio
