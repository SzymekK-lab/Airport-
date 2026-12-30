import type { ModuleDefinition } from '../../shared/module'
import { DashboardPage } from './DashboardPage'
import { ReportsPage } from './ReportsPage'

export default {
  id: 'dashboard',
  order: 70,
  routes: [
    {
      path: '/panel',
      label: 'Panel dyrektora',
      element: <DashboardPage />,
      roles: ['DIRECTOR', 'ADMINISTRATION'],
    },
    {
      path: '/panel/raporty',
      label: 'Raporty',
      element: <ReportsPage />,
      roles: ['DIRECTOR', 'ADMINISTRATION', 'TECHNICIAN', 'SECURITY_OFFICER'],
    },
  ],
} satisfies ModuleDefinition
