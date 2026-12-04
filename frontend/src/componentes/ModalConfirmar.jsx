export default function ModalConfirmar({ mensaje, onConfirmar, onCancelar, cargando }) {
  return (
    <div className="modal-fondo" onClick={onCancelar}>
      <div className="modal-caja modal-chica" onClick={(e) => e.stopPropagation()}>
        <div className="text-center">
          <div className="icono-peligro mb-3"><i className="bi bi-trash3-fill" /></div>
          <h5 className="mb-2">¿Eliminar registro?</h5>
          <p className="texto-suave mb-4">{mensaje}</p>
          <div className="d-flex gap-2 justify-content-center">
            <button className="btn btn-fantasma" onClick={onCancelar} disabled={cargando}>Cancelar</button>
            <button className="btn btn-peligro" onClick={onConfirmar} disabled={cargando}>
              {cargando ? <span className="spinner-border spinner-border-sm" /> : 'Sí, eliminar'}
            </button>
          </div>
        </div>
      </div>
    </div>
  )
}
