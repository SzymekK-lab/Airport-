import type { ModuleDefinition } from '../../shared/module'
import { Page } from '../../shared/ui'

export default {
  id: 'checkin',
  order: 30,
  routes: [
    {
      path: '/odprawa',
      label: 'Odprawa',
      element: <Page title="Odprawa i terminal">Tu powstanie odprawa online, karty pokładowe i tablica lotów.</Page>,
    },
  ],
} satisfies ModuleDefinition
