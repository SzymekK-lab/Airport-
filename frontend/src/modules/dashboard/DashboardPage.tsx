import { useState, type ReactNode } from 'react'
import { formatDateTime, formatMoney } from '../../shared/format'
import { Button, ErrorMessage, Loading, Page } from '../../shared/ui'
import { useApi } from '../../shared/useApi'
import styles from './dashboard.module.css'
import { formatPeriod } from './dates'
import { FLIGHT_STATUSES, type Dashboard } from './types'

const PERIODS = [
  { value: 'TODAY', label: 'Dziś' },
  { value: 'LAST_7_DAYS', label: '7 dni' },
  { value: 'LAST_30_DAYS', label: '30 dni' },
]

export function DashboardPage() {
  const [period, setPeriod] = useState('TODAY')
  const { data, error, loading, reload } = useApi<Dashboard>(`/dashboard?period=${period}`)

  return (
    <Page title="Panel dyrektora">
      <div className={styles.toolbar}>
        <div role="group" aria-label="Okres" className={styles.periods}>
          {PERIODS.map((p) => (
            <button key={p.value} type="button" aria-pressed={p.value === period} onClick={() => setPeriod(p.value)}>
              {p.label}
            </button>
          ))}
        </div>
        {data && !error && (
          <span className="muted">
            {formatPeriod(data.from, data.to)}, dane z {formatDateTime(data.generatedAt)}
          </span>
        )}
        <Button variant="secondary" onClick={reload} disabled={loading}>
          Odśwież
        </Button>
      </div>
      {error && <ErrorMessage error={error} />}
      {loading && !data && <Loading />}
      {data && !error && (
        <div aria-busy={loading}>
          <Indicators data={data} />
          <UpcomingFlights flights={data.upcomingFlights} />
        </div>
      )}
    </Page>
  )
}

function Indicators({ data }: { data: Dashboard }) {
  const { flights, reservations, checkIns, baggage, staff, security } = data
  return (
    <div className={styles.grid}>
      <Area title="Loty">
        {flights && (
          <>
            <Figure main label="Zaplanowane odloty" value={flights.flights} />
            <Figure label="Opóźnione" value={flights.delayed} alert />
            <Figure label="Odwołane" value={flights.cancelled} alert />
          </>
        )}
      </Area>
      <Area title="Sprzedaż">
        {reservations && (
          <>
            <Figure main label="Przychód" value={formatMoney(reservations.revenue)} />
            <Figure label="Rezerwacje" value={reservations.reservations} />
            <Figure label="Pasażerowie" value={reservations.passengers} />
          </>
        )}
      </Area>
      <Area title="Odprawa">
        {checkIns && (
          <>
            <Figure main label="Odprawy" value={checkIns.checkIns} />
            <Figure label="Wejścia na pokład" value={checkIns.boarded} />
          </>
        )}
      </Area>
      <Area title="Bagaż i obsługa naziemna">
        {baggage && (
          <>
            <Figure main label="Zarejestrowany bagaż" value={baggage.baggage} />
            <Figure label="Operacje naziemne" value={baggage.groundOperations} />
            <Figure label="Otwarte sprawy teraz" value={baggage.openCases} alert />
          </>
        )}
      </Area>
      <Area title="Personel i infrastruktura (teraz)">
        {staff && (
          <>
            <Figure main label="Aktywni pracownicy" value={staff.activeEmployees} />
            <Figure label="Otwarte zadania" value={staff.openTasks} />
            <Figure label="Otwarte usterki" value={staff.openFaults} alert />
          </>
        )}
      </Area>
      <Area title="Bezpieczeństwo">
        {security && (
          <>
            <Figure main label="Zgłoszone incydenty" value={security.incidents} />
            <Figure label="Otwarte incydenty teraz" value={security.openIncidents} alert />
          </>
        )}
      </Area>
    </div>
  )
}

function Area({ title, children }: { title: string; children: ReactNode }) {
  return (
    <section className={styles.area} aria-label={title}>
      <h2>{title}</h2>
      {children ? <dl>{children}</dl> : <p className="muted">Moduł nie odpowiada. Pozostałe dane są aktualne.</p>}
    </section>
  )
}

/** Wskaźnik z alert wyróżnia się, gdy jest większy od zera: kolorem i znakiem, nie samym kolorem. */
function Figure({
  label,
  value,
  main,
  alert,
}: {
  label: string
  value: number | string
  main?: boolean
  alert?: boolean
}) {
  const warn = alert && value !== 0
  return (
    <div className={main ? styles.main : undefined}>
      <dt>{label}</dt>
      <dd className={warn ? styles.warn : undefined}>
        {warn && <span aria-hidden="true">▲ </span>}
        {typeof value === 'number' ? value.toLocaleString('pl-PL') : value}
      </dd>
    </div>
  )
}

function UpcomingFlights({ flights }: { flights: Dashboard['upcomingFlights'] }) {
  return (
    <section className={styles.area} aria-label="Najbliższe loty">
      <h2>Najbliższe odloty (7 dni)</h2>
      {!flights && <p className="muted">Moduł lotów nie odpowiada.</p>}
      {flights?.length === 0 && <p className="muted">Brak zaplanowanych odlotów.</p>}
      {flights && flights.length > 0 && (
        <ul className={styles.flights}>
          {flights.map((f) => (
            <li key={f.id}>
              <strong>{f.number}</strong>
              <span>
                {f.departureIata} – {f.arrivalIata}
              </span>
              <span>{formatDateTime(f.departureAt)}</span>
              <span className="muted">{FLIGHT_STATUSES[f.status]}</span>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
