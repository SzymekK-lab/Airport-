import type { ModuleDefinition } from '../../shared/module'
import { Page } from '../../shared/ui'

export default {
  id: 'baggage',
  order: 40,
  routes: [
    {
      path: '/bagaz',
      label: 'Bagaż',
      element: <Page title="Bagaż i obsługa naziemna">Tu powstanie rejestracja i śledzenie bagażu oraz obsługa samolotu.</Page>,
      roles: ['CHECKIN_AGENT', 'GROUND_HANDLER'],
    },
  ],
} satisfies ModuleDefinition
