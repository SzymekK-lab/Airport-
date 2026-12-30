import type { ReactNode } from 'react'
import { Navigate, useLocation } from 'react-router'
import { useAuth } from '../shared/auth'
import { canAccess, type ModuleRoute } from '../shared/module'
import { Page } from '../shared/ui'

/** Tylko wygoda interfejsu. Prawdziwą kontrolę wykonuje serwer. */
export function RequireAccess({ route, children }: { route: ModuleRoute; children: ReactNode }) {
  const { user } = useAuth()
  const location = useLocation()
  if (canAccess(route, user)) return children
  if (!user) return <Navigate to="/logowanie" state={{ from: location.pathname }} replace />
  return <Page title="Brak dostępu">Twoja rola nie obejmuje tej części systemu.</Page>
}
