import axios from 'axios'

// Cliente HTTP único para toda la app
const cliente = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
  headers: { 'Content-Type': 'application/json' },
})

// Extrae un mensaje legible desde la respuesta de error del backend
export function mensajeDeError(error) {
  if (!error.response) return 'No se pudo conectar con el servidor. ¿Está corriendo el backend?'
  return error.response.data?.mensaje || 'Ocurrió un error inesperado'
}

export default cliente
