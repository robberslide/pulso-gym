import { createContext, useContext, useEffect, useState } from 'react'

export const CANTIDAD_MAXIMA = 12

const sinCarrito = () => {}
// Valor por defecto (fuera del portal): carrito vacío
const ContextoCarrito = createContext({
  items: [], agregar: sinCarrito, cambiarCantidad: sinCarrito, quitar: sinCarrito, vaciar: sinCarrito, totalUnidades: 0, total: 0,
})

const clave = (socioId) => `pulsogym_carrito_${socioId}`

function leer(socioId) {
  try {
    return JSON.parse(localStorage.getItem(clave(socioId))) || []
  } catch {
    return []
  }
}

/*
  Carrito de planes del cliente. Se guarda en el navegador (por socio),
  así no se pierde al recargar. Cada ítem: { plan, cantidad }.
*/
export function ProveedorCarrito({ socioId, children }) {
  const [items, setItems] = useState(() => leer(socioId))

  useEffect(() => {
    try {
      localStorage.setItem(clave(socioId), JSON.stringify(items))
    } catch {
      /* sin almacenamiento: el carrito dura hasta recargar */
    }
  }, [items, socioId])

  const agregar = (plan) =>
    setItems((actual) => {
      const existe = actual.find((i) => i.plan.id === plan.id)
      if (existe) {
        return actual.map((i) => (i.plan.id === plan.id ? { ...i, cantidad: Math.min(CANTIDAD_MAXIMA, i.cantidad + 1) } : i))
      }
      return [...actual, { plan, cantidad: 1 }]
    })

  const cambiarCantidad = (planId, cantidad) =>
    setItems((actual) =>
      actual.map((i) => (i.plan.id === planId ? { ...i, cantidad: Math.max(1, Math.min(CANTIDAD_MAXIMA, cantidad)) } : i))
    )

  const quitar = (planId) => setItems((actual) => actual.filter((i) => i.plan.id !== planId))
  const vaciar = () => setItems([])

  const totalUnidades = items.reduce((t, i) => t + i.cantidad, 0)
  const total = items.reduce((t, i) => t + i.plan.precioMensual * i.plan.duracionMeses * i.cantidad, 0)

  return (
    <ContextoCarrito.Provider value={{ items, agregar, cambiarCantidad, quitar, vaciar, totalUnidades, total }}>
      {children}
    </ContextoCarrito.Provider>
  )
}

export const useCarrito = () => useContext(ContextoCarrito)
