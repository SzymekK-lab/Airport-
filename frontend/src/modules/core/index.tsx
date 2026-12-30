import type { ModuleDefinition } from '../../shared/module'
import { LoginPage } from './LoginPage'

export default {
  id: 'core',
  order: 90,
  routes: [{ path: '/logowanie', element: <LoginPage /> }],
} satisfies ModuleDefinition
