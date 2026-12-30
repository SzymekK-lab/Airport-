import type { ModuleDefinition } from '../../shared/module'
import { Page } from '../../shared/ui'

export default {
  id: 'staff',
  order: 50,
  routes: [
    {
      path: '/personel',
      label: 'Personel',
      element: <Page title="Personel i utrzymanie">Tu powstaną grafiki, zadania, wyposażenie i usterki.</Page>,
      roles: ['ADMINISTRATION', 'GROUND_HANDLER', 'TECHNICIAN'],
    },
  ],
} satisfies ModuleDefinition
