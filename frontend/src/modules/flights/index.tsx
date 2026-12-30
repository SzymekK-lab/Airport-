import type { ModuleDefinition } from '../../shared/module'
import { AirportsPage } from './AirportsPage'

export default {
  id: 'flights',
  order: 20,
  routes: [{ path: '/loty/lotniska', label: 'Lotniska', element: <AirportsPage />, roles: ['ATC_CONTROLLER'] }],
} satisfies ModuleDefinition
