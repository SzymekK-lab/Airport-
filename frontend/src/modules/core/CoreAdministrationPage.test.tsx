import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, expect, it, vi } from 'vitest'
import { AuditEventsPage } from './AuditEventsPage'
import { SettingsPage } from './SettingsPage'

afterEach(() => vi.unstubAllGlobals())

it('updates a setting and reloads its author and change time', async () => {
  const fetchMock = vi.fn(async (_url: string, init: RequestInit) => {
    if (init.method === 'GET') {
      return Response.json([
        {
          id: 'setting-1',
          key: 'core.demo.flag',
          value: 'off',
          authorId: 'account-1',
          changedAt: '2026-12-31T12:00:00Z',
        },
      ])
    }
    return Response.json({
      id: 'setting-1',
      key: 'core.demo.flag',
      value: JSON.parse(String(init.body)).value,
      authorId: 'account-1',
      changedAt: '2026-12-31T13:00:00Z',
    })
  })
  vi.stubGlobal('fetch', fetchMock)
  render(<SettingsPage />)

  await userEvent.click(await screen.findByRole('button', { name: 'Edytuj' }))
  await userEvent.clear(screen.getByLabelText('Wartość'))
  await userEvent.type(screen.getByLabelText('Wartość'), 'on')
  await userEvent.click(screen.getByRole('button', { name: 'Zapisz parametr' }))

  expect(await screen.findByText('Parametr zapisano; zmianę odnotowano w dzienniku.')).toBeInTheDocument()
  expect(fetchMock).toHaveBeenCalledWith(
    '/api/v1/settings/core.demo.flag',
    expect.objectContaining({ method: 'PUT', body: JSON.stringify({ value: 'on' }) }),
  )
})

it('filters audit events and opens their details', async () => {
  const event = {
    id: 'event-1',
    accountId: 'account-1',
    component: 'core',
    kind: 'SETTING_CHANGED',
    level: 'INFO',
    occurredAt: '2026-12-31T13:00:00Z',
    objectId: 'setting-1',
    correlationId: 'correlation-1',
    description: 'Zmieniono parametr core.demo.flag.',
  }
  const fetchMock = vi.fn(async (url: string) =>
    url.endsWith('/event-1') ? Response.json(event) : Response.json({ items: [event], page: 0, size: 20, total: 1 }),
  )
  vi.stubGlobal('fetch', fetchMock)
  render(<AuditEventsPage />)

  expect(await screen.findByText('SETTING_CHANGED')).toBeInTheDocument()
  await userEvent.type(screen.getByLabelText('Rodzaj zdarzenia'), 'SETTING_CHANGED')
  await userEvent.type(screen.getByLabelText('Identyfikator konta'), 'account-1')
  await userEvent.click(screen.getByRole('button', { name: 'Filtruj' }))
  await userEvent.click(await screen.findByRole('button', { name: 'Otwórz' }))

  expect(await screen.findByText('Zmieniono parametr core.demo.flag.')).toBeInTheDocument()
  expect(fetchMock).toHaveBeenCalledWith(
    expect.stringContaining('kind=SETTING_CHANGED'),
    expect.objectContaining({ method: 'GET' }),
  )
})
