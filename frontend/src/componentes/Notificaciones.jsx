import { createContext, useCallback, useContext, useState } from 'react'

const ContextoNotificaciones = createContext(() => {})

export function ProveedorNotificaciones({ children }) {
  const [lista, setLista] = useState([])

  const notificar = useCallback((texto, tipo = 'exito') => {
    const id = Date.now() + Math.random()
    setLista((prev) => [...prev, { id, texto, tipo }])
    setTimeout(() => setLista((prev) => prev.filter((n) => n.id !== id)), 3500)
  }, [])

  return (
    <ContextoNotificaciones.Provider value={notificar}>
      {children}
      <div className="pila-notificaciones">
        {lista.map((n) => (
          <div key={n.id} className={`notificacion notificacion-${n.tipo}`}>
            <i className={`bi ${n.tipo === 'exito' ? 'bi-check-circle-fill' : 'bi-exclamation-triangle-fill'} me-2`} />
            {n.texto}
          </div>
        ))}
      </div>
    </ContextoNotificaciones.Provider>
  )
}

export const useNotificar = () => useContext(ContextoNotificaciones)
