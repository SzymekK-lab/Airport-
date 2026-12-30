import { useState, type FormEvent } from 'react'
import { api } from '../../shared/api'
import { formatDateTime } from '../../shared/format'
import { Button, ErrorMessage, Field, Loading, Page, Table } from '../../shared/ui'
import { useApi } from '../../shared/useApi'
import styles from './dashboard.module.css'
import { addDays, airportDay, formatPeriod } from './dates'
import { FLIGHT_STATUSES, type Report, type ReportSummary, type ReportType } from './types'

const HISTORY_SIZE = 10
const PREVIEW_ROWS = 100

export function ReportsPage() {
  const types = useApi<ReportType[]>('/reports/types')
  const [page, setPage] = useState(0)
  const history = useApi<{ items: ReportSummary[]; total: number }>(`/reports?page=${page}&size=${HISTORY_SIZE}`)
  const [report, setReport] = useState<Report | null>(null)
  const [error, setError] = useState<Error | null>(null)
  const [busy, setBusy] = useState(false)

  async function run(action: () => Promise<void>) {
    setBusy(true)
    setError(null)
    try {
      await action()
    } catch (e) {
      setError(e as Error)
    } finally {
      setBusy(false)
    }
  }

  const create = (request: object) =>
    run(async () => {
      setReport(await api.post<Report>('/reports', request))
      setPage(0)
      history.reload()
    })
  const open = (id: string) => run(async () => setReport(await api.get<Report>(`/reports/${id}`)))
  const download = (r: Report, format: 'csv' | 'pdf') =>
    run(async () => save(await api.blob(`/reports/${r.id}/${format}`), `${r.fileName}.${format}`))

  return (
    <Page title="Raporty">
      {types.error && <ErrorMessage error={types.error} />}
      {types.loading && !types.data && <Loading />}
      {types.data && <ReportForm types={types.data} busy={busy} onSubmit={create} />}
      {error && <ErrorMessage error={error} />}
      {report && <ReportView report={report} busy={busy} onDownload={(format) => download(report, format)} />}
      <section className="card" aria-label="Moje raporty">
        <h2 className={styles.sectionTitle}>Moje raporty</h2>
        {history.error && <ErrorMessage error={history.error} />}
        {history.loading && !history.data && <Loading />}
        {history.data && (
          <>
            <Table
              rows={history.data.items}
              rowKey={(r) => r.id}
              empty="Nie masz jeszcze żadnego raportu."
              columns={[
                { header: 'Raport', cell: (r) => r.title },
                { header: 'Okres', cell: (r) => (r.periodic ? formatPeriod(r.from, r.to) : 'stan bieżący') },
                { header: 'Pozycje', cell: (r) => r.rowCount },
                { header: 'Utworzono', cell: (r) => formatDateTime(r.createdAt) },
                {
                  header: 'Podgląd',
                  cell: (r) => (
                    <Button variant="secondary" disabled={busy} onClick={() => open(r.id)}>
                      Otwórz
                    </Button>
                  ),
                },
              ]}
            />
            {history.data.total > HISTORY_SIZE && (
              <div className={styles.pages}>
                <Button variant="secondary" disabled={page === 0} onClick={() => setPage(page - 1)}>
                  Nowsze
                </Button>
                <span>
                  Strona {page + 1} z {Math.ceil(history.data.total / HISTORY_SIZE)}
                </span>
                <Button
                  variant="secondary"
                  disabled={(page + 1) * HISTORY_SIZE >= history.data.total}
                  onClick={() => setPage(page + 1)}
                >
                  Starsze
                </Button>
              </div>
            )}
          </>
        )}
      </section>
    </Page>
  )
}

function ReportForm({
  types,
  busy,
  onSubmit,
}: {
  types: ReportType[]
  busy: boolean
  onSubmit: (request: object) => void
}) {
  const today = airportDay(new Date())
  const [type, setType] = useState(types[0]?.type)
  const selected = types.find((t) => t.type === type)

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const { flightStatus, ...rest } = Object.fromEntries(new FormData(event.currentTarget))
    onSubmit({ ...rest, flightStatus: flightStatus || null })
  }

  return (
    <form className={`card ${styles.filters}`} onSubmit={submit}>
      <div className="field">
        <label htmlFor="report-type">Rodzaj raportu</label>
        <select id="report-type" name="type" value={type} onChange={(e) => setType(e.target.value)}>
          {types.map((t) => (
            <option key={t.type} value={t.type}>
              {t.title}
            </option>
          ))}
        </select>
      </div>
      {selected?.periodic && (
        <>
          <Field label="Od" name="from" type="date" defaultValue={addDays(today, -6)} required />
          <Field label="Do" name="to" type="date" defaultValue={today} required />
        </>
      )}
      {selected?.flightStatusFilter && (
        <div className="field">
          <label htmlFor="report-status">Status lotu</label>
          <select id="report-status" name="flightStatus" defaultValue="">
            <option value="">Wszystkie</option>
            {Object.entries(FLIGHT_STATUSES).map(([value, label]) => (
              <option key={value} value={value}>
                {label}
              </option>
            ))}
          </select>
        </div>
      )}
      <Button type="submit" disabled={busy}>
        Utwórz raport
      </Button>
    </form>
  )
}

function ReportView({
  report,
  busy,
  onDownload,
}: {
  report: Report
  busy: boolean
  onDownload: (format: 'csv' | 'pdf') => void
}) {
  const { columns, rows, summary, note } = report.content
  const visible = rows.slice(0, PREVIEW_ROWS).map((cells, index) => ({ cells, index }))
  return (
    <section className="card" aria-label="Podgląd raportu">
      <div className={styles.reportHeader}>
        <div>
          <h2 className={styles.sectionTitle}>{report.title}</h2>
          <p>
            {report.periodic
              ? `Okres: ${formatPeriod(report.from, report.to)}`
              : `Stan na ${formatDateTime(report.createdAt)}`}
            {report.flightStatus && `. Status lotu: ${FLIGHT_STATUSES[report.flightStatus]}`}
          </p>
          <p>Liczba pozycji: {rows.length}</p>
          <p className="muted">{note}</p>
        </div>
        <Button variant="secondary" disabled={busy} onClick={() => onDownload('csv')}>
          Pobierz CSV
        </Button>
        <Button variant="secondary" disabled={busy} onClick={() => onDownload('pdf')}>
          Pobierz PDF
        </Button>
      </div>
      <Table
        rows={visible}
        rowKey={(r) => String(r.index)}
        empty="Brak pozycji dla wybranych filtrów."
        columns={columns.map((header, i) => ({ header, cell: (r: { cells: string[] }) => r.cells[i] }))}
      />
      {rows.length > PREVIEW_ROWS && (
        <p className="muted">Podgląd pokazuje pierwsze {PREVIEW_ROWS} pozycji. Plik zawiera wszystkie.</p>
      )}
      {summary.length > 0 && (
        <dl className={styles.totals}>
          {summary.map((t) => (
            <div key={t.label}>
              <dt>{t.label}:</dt>
              <dd>{t.value}</dd>
            </div>
          ))}
        </dl>
      )}
    </section>
  )
}

function save(file: Blob, name: string) {
  const url = URL.createObjectURL(file)
  const link = document.createElement('a')
  link.href = url
  link.download = name
  link.click()
  // Przeglądarka musi zdążyć rozpocząć pobieranie
  setTimeout(() => URL.revokeObjectURL(url), 1000)
}
