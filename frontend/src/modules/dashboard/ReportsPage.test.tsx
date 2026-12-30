import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, expect, it, vi } from 'vitest'
import { addDays, airportDay } from './dates'
import { ReportsPage } from './ReportsPage'

afterEach(() => vi.unstubAllGlobals())

const types = [
  { type: 'FLIGHTS', title: 'Loty', periodic: true, flightStatusFilter: true },
  { type: 'FAULTS', title: 'Usterki', periodic: false, flightStatusFilter: false },
]
const report = {
  id: 'r1',
  title: 'Loty',
  periodic: true,
  from: '2027-01-10',
  to: '2027-01-12',
  flightStatus: 'DELAYED',
  createdAt: '2027-01-12T10:00:00Z',
  fileName: 'raport-loty',
  content: { columns: ['Lot'], rows: [['ZS1'], ['ZS2']], summary: [{ label: 'Opóźnione', value: '2' }], note: 'Uwaga' },
}

function stubServer(create: () => Response) {
  const fetch = vi.fn(async (url: string, init: RequestInit) => {
    if (init.method === 'POST') return create()
    return Response.json(url.endsWith('/types') ? types : { items: [], total: 0 })
  })
  vi.stubGlobal('fetch', fetch)
  return fetch
}

it('wysyła filtry i pokazuje raport z liczbą pozycji', async () => {
  const fetch = stubServer(() => Response.json(report, { status: 201 }))
  render(<ReportsPage />)

  await userEvent.selectOptions(await screen.findByLabelText('Status lotu'), 'DELAYED')
  await userEvent.click(screen.getByRole('button', { name: 'Utwórz raport' }))

  const preview = await screen.findByRole('region', { name: 'Podgląd raportu' })
  expect(within(preview).getByText('Liczba pozycji: 2')).toBeInTheDocument()
  expect(within(preview).getByText(/10\.01\.2027 – 12\.01\.2027.*Opóźniony/)).toBeInTheDocument()
  const today = airportDay(new Date())
  const body = fetch.mock.calls.find(([, init]) => init.method === 'POST')![1].body as string
  expect(JSON.parse(body)).toEqual({
    type: 'FLIGHTS',
    from: addDays(today, -6),
    to: today,
    flightStatus: 'DELAYED',
  })
})

it('ukrywa okres w raporcie stanu bieżącego i pokazuje błąd reguły', async () => {
  stubServer(() => Response.json({ message: 'Okres może mieć najwyżej 92 dni.' }, { status: 422 }))
  render(<ReportsPage />)

  await userEvent.click(await screen.findByRole('button', { name: 'Utwórz raport' }))
  expect(await screen.findByRole('alert')).toHaveTextContent('najwyżej 92 dni')

  await userEvent.selectOptions(screen.getByLabelText('Rodzaj raportu'), 'FAULTS')
  expect(screen.queryByLabelText('Od')).not.toBeInTheDocument()
  expect(screen.queryByLabelText('Status lotu')).not.toBeInTheDocument()
})

it('liczy dzień w czasie lotniska', () => {
  expect(airportDay(new Date('2027-01-14T23:30:00Z'))).toBe('2027-01-15')
  expect(addDays('2027-03-01', -1)).toBe('2027-02-28')
})
