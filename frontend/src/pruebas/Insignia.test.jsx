import { describe, it, expect } from 'vitest'
import { render, screen } from '@testing-library/react'
import Insignia from '../componentes/Insignia.jsx'

describe('componentes/Insignia', () => {
  it('muestra el estado capitalizado y en verde si está activa', () => {
    render(<Insignia valor="ACTIVA" />)
    const etiqueta = screen.getByText('Activa')
    expect(etiqueta).toHaveClass('insignia-verde')
  })

  it('usa rojo para estados cancelados o vencidos', () => {
    render(<Insignia valor="CANCELADA" />)
    expect(screen.getByText('Cancelada')).toHaveClass('insignia-rojo')
  })

  it('muestra un guion si no hay valor', () => {
    const { container } = render(<Insignia valor={null} />)
    expect(container).toHaveTextContent('—')
  })
})
