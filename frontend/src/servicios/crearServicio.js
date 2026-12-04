import cliente from '../api/cliente.js'

// Crea las 5 operaciones CRUD para un recurso de la API (ej: 'socios')
export default function crearServicio(recurso) {
  return {
    listar: () => cliente.get(`/${recurso}`).then((r) => r.data),
    obtener: (id) => cliente.get(`/${recurso}/${id}`).then((r) => r.data),
    crear: (datos) => cliente.post(`/${recurso}`, datos).then((r) => r.data),
    actualizar: (id, datos) => cliente.put(`/${recurso}/${id}`, datos).then((r) => r.data),
    eliminar: (id) => cliente.delete(`/${recurso}/${id}`),
  }
}
