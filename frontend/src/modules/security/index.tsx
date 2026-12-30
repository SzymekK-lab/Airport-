import type { ModuleDefinition } from '../../shared/module'
import { Page } from '../../shared/ui'

export default {
  id: 'security',
  order: 60,
  routes: [
    {
      path: '/bezpieczenstwo',
      label: 'Bezpieczeństwo',
      element: <Page title="Bezpieczeństwo i usługi">Tu powstanie obsługa incydentów, przepustek i usług lotniskowych.</Page>,
      roles: ['SECURITY_OFFICER'],
    },
  ],
} satisfies ModuleDefinition
