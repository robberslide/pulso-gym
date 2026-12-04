import cliente from '../api/cliente.js'

const datos = (r) => r.data
const base = (socioId) => `/portal/${socioId}`

// Endpoints del portal del cliente (/api/portal)
const portalServicio = {
  perfil: (socioId) => cliente.get(`${base(socioId)}/perfil`).then(datos),
  actualizarPerfil: (socioId, perfil) => cliente.put(`${base(socioId)}/perfil`, perfil).then(datos),
  cambiarPassword: (socioId, actual, nueva) => cliente.put(`${base(socioId)}/password`, { actual, nueva }),
  membresias: (socioId) => cliente.get(`${base(socioId)}/membresias`).then(datos),
  pagos: (socioId) => cliente.get(`${base(socioId)}/pagos`).then(datos),
  reservas: (socioId) => cliente.get(`${base(socioId)}/reservas`).then(datos),
  asistencias: (socioId) => cliente.get(`${base(socioId)}/asistencias`).then(datos),
  contratar: (socioId, planId, metodoPago) =>
    cliente.post(`${base(socioId)}/contratar`, { planId, metodoPago }).then(datos),
  // Paga el carrito: items = [{ planId, cantidad }]
  comprar: (socioId, items, metodoPago) => cliente.post(`${base(socioId)}/pedidos`, { items, metodoPago }).then(datos),
  pedidos: (socioId) => cliente.get(`${base(socioId)}/pedidos`).then(datos),
  reservar: (socioId, claseId, fecha) => cliente.post(`${base(socioId)}/reservas`, { claseId, fecha }).then(datos),
  cancelarReserva: (socioId, reservaId) =>
    cliente.put(`${base(socioId)}/reservas/${reservaId}/cancelar`).then(datos),
  cupos: (claseId, fecha) =>
    cliente.get(`/portal/clases/${claseId}/cupos`, { params: { fecha } }).then((r) => r.data.disponibles),
}

export default portalServicio
