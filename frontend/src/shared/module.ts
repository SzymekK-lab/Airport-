import type { ReactNode } from 'react'
import type { Role, User } from './auth'

export interface ModuleRoute {
  /** Pełny adres, np. "/loty/lotniska". */
  path: string
  element: ReactNode
  /** Nazwa w menu. Bez niej ekran działa, ale nie ma go w menu. */
  label?: string
  /** Role z dostępem. Bez tego pola ekran jest publiczny. */
  roles?: Role[]
}

export interface ModuleDefinition {
  id: string
  /** Kolejność w menu. */
  order: number
  routes: ModuleRoute[]
}

export function canAccess(route: ModuleRoute, user: User | null): boolean {
  return !route.roles || route.roles.some((role) => user?.roles.includes(role))
}
