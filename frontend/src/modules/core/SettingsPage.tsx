import { useState, type FormEvent } from 'react'
import { api, ApiError } from '../../shared/api'
import { Button, ErrorMessage, Field, Loading, Page, Success, Table } from '../../shared/ui'
import { useApi } from '../../shared/useApi'

interface Setting {
  id: string
  key: string
  value: string
  authorId: string
  changedAt: string
}

function formatTime(value: string) {
  return new Date(value).toLocaleString('pl-PL')
}

export function SettingsPage() {
  const settings = useApi<Setting[]>('/settings')
  const [key, setKey] = useState('')
  const [value, setValue] = useState('')
  const [selectedKey, setSelectedKey] = useState<string | null>(null)
  const [error, setError] = useState<Error | null>(null)
  const [saved, setSaved] = useState(false)
  const [busy, setBusy] = useState(false)
  const fields = error instanceof ApiError ? error.fields : {}

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setBusy(true)
    setError(null)
    setSaved(false)
    try {
      const setting = await api.put<Setting>(`/settings/${encodeURIComponent(key.trim())}`, { value })
      setKey(setting.key)
      setValue(setting.value)
      setSelectedKey(setting.key)
      setSaved(true)
      settings.reload()
    } catch (e) {
      setError(e as Error)
    } finally {
      setBusy(false)
    }
  }

  function edit(setting: Setting) {
    setKey(setting.key)
    setValue(setting.value)
    setSelectedKey(setting.key)
    setError(null)
    setSaved(false)
  }

  return (
    <Page title="Ustawienia systemu">
      <section className="card" aria-label="Parametry systemu">
        {settings.error && <ErrorMessage error={settings.error} />}
        {settings.loading && <Loading />}
        {settings.data && (
          <Table
            rows={settings.data}
            rowKey={(setting) => setting.id}
            empty="Nie skonfigurowano jeszcze żadnych parametrów."
            columns={[
              { header: 'Klucz', cell: (setting) => setting.key },
              { header: 'Wartość', cell: (setting) => setting.value },
              { header: 'Autor', cell: (setting) => setting.authorId },
              { header: 'Zmieniono', cell: (setting) => formatTime(setting.changedAt) },
              {
                header: 'Akcja',
                cell: (setting) => (
                  <Button variant="secondary" onClick={() => edit(setting)}>
                    Edytuj
                  </Button>
                ),
              },
            ]}
          />
        )}
      </section>

      <form className="card form" onSubmit={submit}>
        {error && <ErrorMessage error={error} />}
        {saved && <Success>Parametr zapisano; zmianę odnotowano w dzienniku.</Success>}
        <Field
          label="Klucz"
          name="key"
          value={key}
          onChange={(event) => setKey(event.target.value)}
          disabled={selectedKey !== null}
          error={fields.key}
          required
        />
        <Field
          label="Wartość"
          name="value"
          value={value}
          onChange={(event) => setValue(event.target.value)}
          error={fields.value}
          required
        />
        <Button type="submit" disabled={busy}>
          Zapisz parametr
        </Button>
        {selectedKey !== null && (
          <Button
            variant="secondary"
            disabled={busy}
            onClick={() => {
              setKey('')
              setValue('')
              setSelectedKey(null)
              setError(null)
              setSaved(false)
            }}
          >
            Nowy parametr
          </Button>
        )}
      </form>
    </Page>
  )
}
