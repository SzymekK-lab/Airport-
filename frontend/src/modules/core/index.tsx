import type { ModuleDefinition } from '../../shared/module'
import { AuditEventsPage } from './AuditEventsPage'
import { LoginPage } from './LoginPage'
import { SettingsPage } from './SettingsPage'

export default {
  id: 'core',
  order: 90,
  routes: [
    { path: '/logowanie', element: <LoginPage /> },
    {
      path: '/administracja/ustawienia',
      element: <SettingsPage />,
      label: 'Ustawienia systemu',
      roles: ['SYSTEM_ADMIN'],
    },
    {
      path: '/administracja/dziennik',
      element: <AuditEventsPage />,
      label: 'Dziennik zdarzeń',
      roles: ['SYSTEM_ADMIN'],
    },
  ],
} satisfies ModuleDefinition
