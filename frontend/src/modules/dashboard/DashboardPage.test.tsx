import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, expect, it, vi } from 'vitest'
import { DashboardPage } from './DashboardPage'
import type { Dashboard } from './types'

afterEach(() => vi.unstubAllGlobals())

const data: Dashboard = {
  from: '2027-01-15',
  to: '2027-01-15',
  generatedAt: '2027-01-15T10:00:00Z',
  flights: { flights: 9, delayed: 2, cancelled: 0 },
  reservations: { reservations: 4, passengers: 5, revenue: 1200.5 },
  checkIns: { checkIns: 3, boarded: 1 },
  baggage: { baggage: 6, openCases: 0, groundOperations: 8 },
  staff: { activeEmployees: 12, openTasks: 7, openFaults: 0 },
  security: null,
  upcomingFlights: [],
}

it('pokazuje wskaźniki, zmienia okres i nie ukrywa danych przy awarii jednego modułu', async () => {
  const fetch = vi.fn(async (url: string) =>
    Response.json(url.includes('LAST_7_DAYS') ? { ...data, from: '2027-01-09' } : data),
  )
  vi.stubGlobal('fetch', fetch)
  render(<DashboardPage />)

  const flights = await screen.findByRole('region', { name: 'Loty' })
  expect(within(flights).getByText('Opóźnione').nextSibling).toHaveTextContent('2')
  const security = screen.getByRole('region', { name: 'Bezpieczeństwo' })
  expect(within(security).getByText(/Moduł nie odpowiada/)).toBeInTheDocument()
  expect(screen.getByText('Brak zaplanowanych odlotów.')).toBeInTheDocument()

  await userEvent.click(screen.getByRole('button', { name: '7 dni' }))
  expect(await screen.findByText(/09\.01\.2027 – 15\.01\.2027/)).toBeInTheDocument()
  expect(screen.getByRole('button', { name: '7 dni' })).toHaveAttribute('aria-pressed', 'true')
})

it('pokazuje błąd serwera', async () => {
  vi.stubGlobal(
    'fetch',
    vi.fn(async () => Response.json({ message: 'Wystąpił błąd serwera.' }, { status: 500 })),
  )
  render(<DashboardPage />)
  expect(await screen.findByRole('alert')).toHaveTextContent('Wystąpił błąd serwera.')
})
