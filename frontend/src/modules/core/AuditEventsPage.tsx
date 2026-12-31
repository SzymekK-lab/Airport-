import { useState, type FormEvent } from 'react'
import { Button, ErrorMessage, Field, Loading, Page, Table } from '../../shared/ui'
import { useApi } from '../../shared/useApi'

interface AuditEvent {
  id: string
  accountId: string | null
  component: string
  kind: string
  level: string
  occurredAt: string
  objectId: string | null
  correlationId: string | null
  description: string
}

interface PageResponse<T> {
  items: T[]
  page: number
  size: number
  total: number
}

interface Filters {
  from: string
  to: string
  kind: string
  accountId: string
  page: number
}

function auditPath(filters: Filters) {
  const params = new URLSearchParams({ page: String(filters.page), size: '20' })
  if (filters.from) params.set('from', new Date(filters.from).toISOString())
  if (filters.to) params.set('to', new Date(filters.to).toISOString())
  if (filters.kind) params.set('kind', filters.kind)
  if (filters.accountId) params.set('accountId', filters.accountId)
  return `/audit-events?${params}`
}

function formatTime(value: string) {
  return new Date(value).toLocaleString('pl-PL')
}

export function AuditEventsPage() {
  const [filters, setFilters] = useState<Filters>({ from: '', to: '', kind: '', accountId: '', page: 0 })
  const [selectedId, setSelectedId] = useState<string | null>(null)
  const events = useApi<PageResponse<AuditEvent>>(auditPath(filters))
  const detail = useApi<AuditEvent>(selectedId ? `/audit-events/${selectedId}` : null)

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    setFilters({
      from: String(form.get('from') ?? ''),
      to: String(form.get('to') ?? ''),
      kind: String(form.get('kind') ?? '').trim(),
      accountId: String(form.get('accountId') ?? '').trim(),
      page: 0,
    })
  }

  return (
    <Page title="Dziennik zdarzeń">
      <form className="card form" onSubmit={submit}>
        <Field label="Od" name="from" type="datetime-local" />
        <Field label="Do" name="to" type="datetime-local" />
        <Field label="Rodzaj zdarzenia" name="kind" />
        <Field label="Identyfikator konta" name="accountId" />
        <Button type="submit">Filtruj</Button>
      </form>

      <section className="card" aria-label="Wpisy dziennika">
        {events.error && <ErrorMessage error={events.error} />}
        {events.loading && <Loading />}
        {events.data && (
          <>
            <Table
              rows={events.data.items}
              rowKey={(item) => item.id}
              empty="Brak wpisów dla wybranych filtrów."
              columns={[
                { header: 'Czas', cell: (item) => formatTime(item.occurredAt) },
                { header: 'Rodzaj', cell: (item) => item.kind },
                { header: 'Poziom', cell: (item) => item.level },
                { header: 'Konto', cell: (item) => item.accountId ?? 'Proces systemowy' },
                { header: 'Moduł', cell: (item) => item.component },
                {
                  header: 'Szczegóły',
                  cell: (item) => (
                    <Button variant="secondary" onClick={() => setSelectedId(item.id)}>
                      Otwórz
                    </Button>
                  ),
                },
              ]}
            />
            <div className="pagination">
              <span>
                Strona {events.data.page + 1}; wpisów: {events.data.total}
              </span>
              <Button
                variant="secondary"
                disabled={events.data.page === 0 || events.loading}
                onClick={() => setFilters((current) => ({ ...current, page: Math.max(0, current.page - 1) }))}
              >
                Poprzednia
              </Button>
              <Button
                variant="secondary"
                disabled={(events.data.page + 1) * events.data.size >= events.data.total || events.loading}
                onClick={() => setFilters((current) => ({ ...current, page: current.page + 1 }))}
              >
                Następna
              </Button>
            </div>
          </>
        )}
      </section>

      {selectedId && (
        <section className="card" aria-label="Szczegóły wpisu">
          <h2>Szczegóły wpisu</h2>
          {detail.error && <ErrorMessage error={detail.error} />}
          {detail.loading && <Loading />}
          {detail.data && (
            <dl>
              <dt>Czas</dt>
              <dd>{formatTime(detail.data.occurredAt)}</dd>
              <dt>Rodzaj</dt>
              <dd>{detail.data.kind}</dd>
              <dt>Konto</dt>
              <dd>{detail.data.accountId ?? 'Proces systemowy'}</dd>
              <dt>Opis</dt>
              <dd>{detail.data.description}</dd>
              <dt>Identyfikator korelacji</dt>
              <dd>{detail.data.correlationId ?? 'Brak'}</dd>
            </dl>
          )}
        </section>
      )}
    </Page>
  )
}
