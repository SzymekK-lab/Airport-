import type { ModuleDefinition } from '../../shared/module'
import { Page } from '../../shared/ui'

export default {
  id: 'reservations',
  order: 10,
  routes: [
    {
      path: '/',
      label: 'Strona główna',
      element: <Page title="Zintegrowany System Obsługi Lotniska">Tu powstanie wyszukiwarka lotów i sprzedaż biletów.</Page>,
    },
  ],
} satisfies ModuleDefinition
