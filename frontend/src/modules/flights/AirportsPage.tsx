import { useState, type FormEvent } from 'react'
import { api, ApiError } from '../../shared/api'
import { Button, ErrorMessage, Field, Loading, Page, Success, Table } from '../../shared/ui'
import { useApi } from '../../shared/useApi'

interface Airport {
  id: string
  iata: string
  name: string
  city: string
  country: string
}

/** WZÓR ekranu: lista z API, formularz, błędy pól i odświeżenie po zapisie. */
export function AirportsPage() {
  const airports = useApi<Airport[]>('/public/airports')
  const [error, setError] = useState<Error | null>(null)
  const [added, setAdded] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)
  const fields = error instanceof ApiError ? error.fields : {}

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    setBusy(true)
    setError(null)
    setAdded(null)
    try {
      const airport = await api.post<Airport>('/airports', Object.fromEntries(new FormData(form)))
      setAdded(airport.iata)
      form.reset()
      airports.reload()
    } catch (e) {
      setError(e as Error)
    } finally {
      setBusy(false)
    }
  }

  return (
    <Page title="Lotniska">
      <div className="card">
        {airports.error && <ErrorMessage error={airports.error} />}
        {airports.loading && !airports.data && <Loading />}
        {airports.data && (
          <Table
            rows={airports.data}
            rowKey={(a) => a.id}
            empty="Nie ma jeszcze żadnego lotniska."
            columns={[
              { header: 'IATA', cell: (a) => a.iata },
              { header: 'Nazwa', cell: (a) => a.name },
              { header: 'Miasto', cell: (a) => a.city },
              { header: 'Kraj', cell: (a) => a.country },
            ]}
          />
        )}
      </div>
      <form className="card form" onSubmit={submit}>
        {error && <ErrorMessage error={error} />}
        {added && <Success>Dodano lotnisko {added}.</Success>}
        <Field label="Kod IATA" name="iata" maxLength={3} error={fields.iata} required />
        <Field label="Nazwa" name="name" error={fields.name} required />
        <Field label="Miasto" name="city" error={fields.city} required />
        <Field label="Kraj" name="country" error={fields.country} required />
        <Button type="submit" disabled={busy}>
          Dodaj lotnisko
        </Button>
      </form>
    </Page>
  )
}
