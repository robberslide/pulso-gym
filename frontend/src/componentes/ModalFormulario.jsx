// Formulario genérico: dibuja los inputs según la configuración "campos" de cada página
const SI_NO = [{ valor: 'true', texto: 'Sí' }, { valor: 'false', texto: 'No' }]

export default function ModalFormulario({ titulo, modo = 'crear', campos, valores, opciones, errores, onCambio, onGuardar, onCerrar, guardando }) {
  const enviar = (e) => {
    e.preventDefault()
    onGuardar()
  }

  const esObligatorio = (c) => Boolean(c.requerido || (c.requeridoAlCrear && modo === 'crear'))

  const renderInput = (c) => {
    const comun = {
      id: c.nombre,
      name: c.nombre,
      value: valores[c.nombre] ?? '',
      onChange: (e) => onCambio(c.nombre, e.target.value),
      required: esObligatorio(c),
      className: `form-control ${errores[c.nombre] ? 'is-invalid' : ''}`,
    }
    if (c.tipo === 'textarea') return <textarea rows={3} {...comun} />
    if (c.tipo === 'select' || c.tipo === 'relacion' || c.tipo === 'booleano') {
      const lista = c.tipo === 'booleano' ? SI_NO : c.tipo === 'select' ? c.opciones : (opciones[c.nombre] || []).map((o) => ({ valor: o.id, texto: c.textoOpcion(o) }))
      return (
        <select {...comun} className={`form-select ${errores[c.nombre] ? 'is-invalid' : ''}`}>
          <option value="">Seleccione…</option>
          {lista.map((o) => (
            <option key={o.valor} value={o.valor}>{o.texto}</option>
          ))}
        </select>
      )
    }
    return <input type={c.tipo || 'text'} min={c.min} placeholder={modo === 'editar' && c.placeholderEditar ? c.placeholderEditar : c.placeholder} {...comun} />
  }

  return (
    <div className="modal-fondo" onClick={onCerrar}>
      <div className="modal-caja" onClick={(e) => e.stopPropagation()}>
        <div className="d-flex justify-content-between align-items-center mb-3">
          <h4 className="titulo-modal mb-0">{titulo}</h4>
          <button className="btn btn-icono" onClick={onCerrar} aria-label="Cerrar"><i className="bi bi-x-lg" /></button>
        </div>
        <form onSubmit={enviar} noValidate>
          <div className="row g-3">
            {campos.map((c) => (
              <div key={c.nombre} className={c.ancho === 'completo' || c.tipo === 'textarea' ? 'col-12' : 'col-md-6'}>
                <label htmlFor={c.nombre} className="form-label">
                  {c.etiqueta} {esObligatorio(c) && <span className="marca-acento">*</span>}
                </label>
                {renderInput(c)}
                {errores[c.nombre] && <div className="invalid-feedback">{errores[c.nombre]}</div>}
              </div>
            ))}
          </div>
          <div className="d-flex justify-content-end gap-2 mt-4">
            <button type="button" className="btn btn-fantasma" onClick={onCerrar} disabled={guardando}>Cancelar</button>
            <button type="submit" className="btn btn-acento" disabled={guardando}>
              {guardando ? <span className="spinner-border spinner-border-sm" /> : <><i className="bi bi-check2 me-1" />Guardar</>}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}
