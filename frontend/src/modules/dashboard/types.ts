/** Te same nazwy co pl.zsol.flights.api.FlightStatus. */
export const FLIGHT_STATUSES = {
  SCHEDULED: 'Planowany',
  DELAYED: 'Opóźniony',
  BOARDING: 'Wejście na pokład',
  BOARDING_COMPLETED: 'Zakończono wejście',
  DEPARTED: 'Odleciał',
  ARRIVED: 'Wylądował',
  CANCELLED: 'Odwołany',
} as const

export type FlightStatus = keyof typeof FLIGHT_STATUSES

/** Moduł, który nie odpowiedział, ma null zamiast wskaźników. */
export interface Dashboard {
  from: string
  to: string
  generatedAt: string
  flights: { flights: number; delayed: number; cancelled: number } | null
  reservations: { reservations: number; passengers: number; revenue: number } | null
  checkIns: { checkIns: number; boarded: number } | null
  baggage: { baggage: number; openCases: number; groundOperations: number } | null
  staff: { activeEmployees: number; openTasks: number; openFaults: number } | null
  security: { incidents: number; openIncidents: number } | null
  upcomingFlights:
    | {
        id: string
        number: string
        departureIata: string
        arrivalIata: string
        departureAt: string
        status: FlightStatus
      }[]
    | null
}

export interface ReportType {
  type: string
  title: string
  periodic: boolean
  flightStatusFilter: boolean
}

export interface ReportSummary {
  id: string
  title: string
  periodic: boolean
  from: string
  to: string
  createdAt: string
  rowCount: number
}

export interface Report {
  id: string
  title: string
  periodic: boolean
  from: string
  to: string
  flightStatus: FlightStatus | null
  createdAt: string
  fileName: string
  content: {
    columns: string[]
    rows: string[][]
    summary: { label: string; value: string }[]
    note: string
  }
}
