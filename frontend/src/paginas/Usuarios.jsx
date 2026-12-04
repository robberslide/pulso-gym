import PaginaCrud from '../componentes/PaginaCrud.jsx'
import Insignia from '../componentes/Insignia.jsx'
import usuarioServicio from '../servicios/usuarioServicio.js'

const columnas = [
  { titulo: 'Usuario', valor: (u) => <strong>{u.nombreUsuario}</strong> },
  { titulo: 'Nombre', valor: (u) => u.nombre },
  { titulo: 'Rol', valor: (u) => <Insignia valor={u.rol} /> },
  { titulo: 'Estado', valor: (u) => <Insignia valor={u.activo ? 'ACTIVO' : 'INACTIVO'} /> },
]

const campos = [
  { nombre: 'nombreUsuario', etiqueta: 'Nombre de usuario', requerido: true, placeholder: 'Ej: jperez' },
  { nombre: 'nombre', etiqueta: 'Nombre completo', requerido: true },
  {
    nombre: 'password', etiqueta: 'Contraseña', tipo: 'password', requeridoAlCrear: true,
    placeholder: 'Mínimo 6 caracteres', placeholderEditar: 'Dejar vacío para mantener la actual',
  },
  {
    nombre: 'rol', etiqueta: 'Rol', tipo: 'select', requerido: true, porDefecto: 'RECEPCION',
    opciones: [
      { valor: 'ADMIN', texto: 'Administrador' },
      { valor: 'RECEPCION', texto: 'Recepción' },
      { valor: 'CLIENTE', texto: 'Cliente' },
    ],
  },
  { nombre: 'activo', etiqueta: 'Activo', tipo: 'booleano', requerido: true, porDefecto: 'true' },
]

export default function Usuarios() {
  return (
    <PaginaCrud
      titulo="Usuarios"
      singular="Usuario"
      icono="bi-shield-lock-fill"
      descripcion="Cuentas del panel (admin y recepción) y de clientes que se registraron en el portal."
      servicio={usuarioServicio}
      columnas={columnas}
      campos={campos}
      textoBusqueda={(u) => `${u.nombreUsuario} ${u.nombre} ${u.rol}`}
      nombreRegistro={(u) => u.nombreUsuario}
    />
  )
}
