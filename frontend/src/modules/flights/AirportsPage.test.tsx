import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, expect, it, vi } from 'vitest'
import { AirportsPage } from './AirportsPage'

afterEach(() => vi.unstubAllGlobals())

/** WZÓR testu ekranu: podmieniamy fetch, sprawdzamy to, co widzi użytkownik. */
it('pokazuje lotniska i błąd pola z serwera', async () => {
  vi.stubGlobal(
    'fetch',
    vi.fn(async (_url: string, init: RequestInit) =>
      init.method === 'GET'
        ? Response.json([{ id: '1', iata: 'KRK', name: 'Balice', city: 'Kraków', country: 'Polska' }])
        : Response.json(
            { message: 'Popraw zaznaczone pola.', fields: { iata: 'Kod IATA to trzy wielkie litery.' } },
            { status: 400 },
          ),
    ),
  )
  render(<AirportsPage />)
  expect(await screen.findByText('Kraków')).toBeInTheDocument()

  await userEvent.type(screen.getByLabelText('Kod IATA'), 'gd')
  await userEvent.type(screen.getByLabelText('Nazwa'), 'Test')
  await userEvent.type(screen.getByLabelText('Miasto'), 'Gdańsk')
  await userEvent.type(screen.getByLabelText('Kraj'), 'Polska')
  await userEvent.click(screen.getByRole('button', { name: 'Dodaj lotnisko' }))

  expect(await screen.findByText('Kod IATA to trzy wielkie litery.')).toBeInTheDocument()
})
