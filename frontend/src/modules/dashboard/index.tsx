import type { ModuleDefinition } from '../../shared/module'
import { Page } from '../../shared/ui'

export default {
  id: 'dashboard',
  order: 70,
  routes: [
    {
      path: '/panel',
      label: 'Panel dyrektora',
      element: <Page title="Panel dyrektora">Tu powstaną wskaźniki i raporty z modułów.</Page>,
      roles: ['DIRECTOR', 'ADMINISTRATION'],
    },
  ],
} satisfies ModuleDefinition
