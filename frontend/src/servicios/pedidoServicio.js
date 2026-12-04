import crearServicio from './crearServicio.js'

// GET, PUT y DELETE sobre /api/pedidos (se crean desde el carrito del cliente)
const pedidoServicio = crearServicio('pedidos')

export default pedidoServicio
