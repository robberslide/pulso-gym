import { useEffect, useMemo, useState } from 'react'
import ModalFormulario from './ModalFormulario.jsx'
import ModalConfirmar from './ModalConfirmar.jsx'
import { useNotificar } from './Notificaciones.jsx'
import { mensajeDeError } from '../api/cliente.js'
import { useSesion } from '../contexto/Sesion.jsx'

/*
  Componente reutilizable que implementa el CRUD completo de una entidad:
  - Leer: lista los registros en una tabla (GET)
  - Crear: formulario en modal (POST)
  - Actualizar: mismo formulario con los datos cargados (PUT)
  - Eliminar: confirmación y DELETE
  Cada página solo le entrega su configuración (servicio, columnas y campos).
*/
export default function PaginaCrud({ titulo, singular, icono, descripcion, servicio, columnas, campos, textoBusqueda, nombreRegistro, femenino = false, puedeEliminar, puedeCrear = true }) {
  const o = femenino ? 'a' : 'o' // concordancia de género: Nuevo/Nueva, creado/creada
  const notificar = useNotificar()
  const { esAdmin } = useSesion()
  const permitirEliminar = puedeEliminar ?? esAdmin // solo ADMIN elimina
  const [filas, setFilas] = useState([])
  const [cargando, setCargando] = useState(true)
  const [errorCarga, setErrorCarga] = useState('')
  const [busqueda, setBusqueda] = useState('')
  const [opciones, setOpciones] = useState({})

  const [modal, setModal] = useState(null) // { modo: 'crear' | 'editar', id }
  const [valores, setValores] = useState({})
  const [errores, setErrores] = useState({})
  const [guardando, setGuardando] = useState(false)

  const [aEliminar, setAEliminar] = useState(null)
  const [eliminando, setEliminando] = useState(false)

  const cargar = async () => {
    setCargando(true)
    setErrorCarga('')
    try {
      setFilas(await servicio.listar())
    } catch (e) {
      setErrorCarga(mensajeDeError(e))
    } finally {
      setCargando(false)
    }
  }

  // Carga las opciones de los <select> que apuntan a otras entidades (ej: socio, plan)
  const cargarOpciones = async () => {
    const relaciones = campos.filter((c) => c.tipo === 'relacion')
    const resultado = {}
    await Promise.all(
      relaciones.map(async (c) => {
        try {
          resultado[c.nombre] = await c.servicio.listar()
        } catch {
          resultado[c.nombre] = []
        }
      })
    )
    setOpciones(resultado)
  }

  useEffect(() => {
    cargar()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const filtradas = useMemo(() => {
    const t = busqueda.trim().toLowerCase()
    if (!t) return filas
    return filas.filter((f) => textoBusqueda(f).toLowerCase().includes(t))
  }, [filas, busqueda, textoBusqueda])

  const abrirCrear = () => {
    const iniciales = {}
    campos.forEach((c) => (iniciales[c.nombre] = c.porDefecto ?? ''))
    setValores(iniciales)
    setErrores({})
    setModal({ modo: 'crear' })
    cargarOpciones()
  }

  const abrirEditar = (fila) => {
    const datos = {}
    campos.forEach((c) => {
      const v = fila[c.nombre]
      if (c.tipo === 'relacion') datos[c.nombre] = v?.id ?? ''
      else if (c.tipo === 'time') datos[c.nombre] = v ? v.slice(0, 5) : ''
      else if (c.tipo === 'booleano') datos[c.nombre] = String(v)
      else datos[c.nombre] = v ?? ''
    })
    setValores(datos)
    setErrores({})
    setModal({ modo: 'editar', id: fila.id })
    cargarOpciones()
  }

  const cambiarValor = (nombre, valor) => {
    setValores((prev) => ({ ...prev, [nombre]: valor }))
    setErrores((prev) => ({ ...prev, [nombre]: undefined }))
  }

  // Transforma los valores del formulario al JSON que espera Spring Boot
  const construirPayload = () => {
    const payload = {}
    campos.forEach((c) => {
      const v = valores[c.nombre]
      if (v === '' || v == null) payload[c.nombre] = null
      else if (c.tipo === 'relacion') payload[c.nombre] = { id: Number(v) }
      else if (c.tipo === 'number') payload[c.nombre] = Number(v)
      else if (c.tipo === 'booleano') payload[c.nombre] = v === true || v === 'true'
      else if (c.tipo === 'password') payload[c.nombre] = v // la contraseña no se recorta
      else payload[c.nombre] = typeof v === 'string' ? v.trim() : v
    })
    return payload
  }

  const validarLocal = () => {
    const errs = {}
    campos.forEach((c) => {
      const obligatorio = c.requerido || (c.requeridoAlCrear && modal.modo === 'crear')
      if (obligatorio && String(valores[c.nombre] ?? '').trim() === '') errs[c.nombre] = 'Este campo es obligatorio'
    })
    setErrores(errs)
    return Object.keys(errs).length === 0
  }

  const guardar = async () => {
    if (!validarLocal()) return
    setGuardando(true)
    try {
      const payload = construirPayload()
      if (modal.modo === 'crear') {
        await servicio.crear(payload)
        notificar(`${singular} cread${o} correctamente`)
      } else {
        await servicio.actualizar(modal.id, payload)
        notificar(`${singular} actualizad${o} correctamente`)
      }
      setModal(null)
      cargar()
    } catch (e) {
      if (e.response?.data?.errores) setErrores(e.response.data.errores)
      notificar(mensajeDeError(e), 'error')
    } finally {
      setGuardando(false)
    }
  }

  const confirmarEliminar = async () => {
    setEliminando(true)
    try {
      await servicio.eliminar(aEliminar.id)
      notificar(`${singular} eliminad${o}`)
      setAEliminar(null)
      cargar()
    } catch (e) {
      notificar(mensajeDeError(e), 'error')
      setAEliminar(null)
    } finally {
      setEliminando(false)
    }
  }

  return (
    <section>
      <div className="encabezado-pagina">
        <div>
          <h1 className="titulo-pagina"><i className={`bi ${icono} marca-acento me-2`} />{titulo}</h1>
          <p className="texto-suave mb-0">{descripcion}</p>
        </div>
        {puedeCrear && (
          <button className="btn btn-acento" onClick={abrirCrear}>
            <i className="bi bi-plus-lg me-1" /> Nuev{o} {singular.toLowerCase()}
          </button>
        )}
      </div>

      <div className="tarjeta">
        <div className="d-flex flex-wrap gap-2 justify-content-between align-items-center mb-3">
          <div className="buscador">
            <i className="bi bi-search" />
            <input className="form-control" placeholder="Buscar…" value={busqueda} onChange={(e) => setBusqueda(e.target.value)} />
          </div>
          <span className="contador">{filtradas.length} registro(s)</span>
        </div>

        {cargando ? (
          <div className="estado-vacio"><span className="spinner-border marca-acento" /></div>
        ) : errorCarga ? (
          <div className="estado-vacio">
            <i className="bi bi-wifi-off" />
            <p>{errorCarga}</p>
            <button className="btn btn-fantasma btn-sm" onClick={cargar}>Reintentar</button>
          </div>
        ) : filtradas.length === 0 ? (
          <div className="estado-vacio">
            <i className="bi bi-inbox" />
            <p>No hay registros para mostrar</p>
          </div>
        ) : (
          <div className="table-responsive">
            <table className="table tabla-gym align-middle mb-0">
              <thead>
                <tr>
                  <th>#</th>
                  {columnas.map((col) => <th key={col.titulo}>{col.titulo}</th>)}
                  <th className="text-end">Acciones</th>
                </tr>
              </thead>
              <tbody>
                {filtradas.map((fila) => (
                  <tr key={fila.id}>
                    <td className="texto-suave">{fila.id}</td>
                    {columnas.map((col) => <td key={col.titulo}>{col.valor(fila)}</td>)}
                    <td className="text-end text-nowrap">
                      <button className="btn btn-icono" title="Editar" onClick={() => abrirEditar(fila)}>
                        <i className="bi bi-pencil-square" />
                      </button>
                      {permitirEliminar && (
                        <button className="btn btn-icono btn-icono-peligro" title="Eliminar" onClick={() => setAEliminar(fila)}>
                          <i className="bi bi-trash3" />
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {modal && (
        <ModalFormulario
          titulo={modal.modo === 'crear' ? `Nuev${o} ${singular.toLowerCase()}` : `Editar ${singular.toLowerCase()} #${modal.id}`}
          campos={campos}
          modo={modal.modo}
          valores={valores}
          opciones={opciones}
          errores={errores}
          onCambio={cambiarValor}
          onGuardar={guardar}
          onCerrar={() => setModal(null)}
          guardando={guardando}
        />
      )}

      {aEliminar && (
        <ModalConfirmar
          mensaje={`Se eliminará "${nombreRegistro(aEliminar)}". Esta acción no se puede deshacer.`}
          onConfirmar={confirmarEliminar}
          onCancelar={() => setAEliminar(null)}
          cargando={eliminando}
        />
      )}
    </section>
  )
}
