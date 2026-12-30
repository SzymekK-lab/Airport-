import { createContext, useContext, useEffect, useState, type ReactNode } from 'react'
import { api } from './api'

/** Te same nazwy co pl.zsol.core.api.Role. */
export type Role =
  | 'PASSENGER'
  | 'CHECKIN_AGENT'
  | 'GROUND_HANDLER'
  | 'ATC_CONTROLLER'
  | 'TERMINAL_AGENT'
  | 'TECHNICIAN'
  | 'SECURITY_OFFICER'
  | 'ADMINISTRATION'
  | 'DIRECTOR'
  | 'SYSTEM_ADMIN'

export interface User {
  accountId: string
  email: string
  firstName: string
  lastName: string
  roles: Role[]
}

interface Auth {
  user: User | null
  loading: boolean
  login: (email: string, password: string) => Promise<void>
  logout: () => Promise<void>
}

const AuthContext = createContext<Auth | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    api
      .get<User | undefined>('/public/auth/me')
      .then((me) => setUser(me ?? null))
      .catch(() => setUser(null))
      .finally(() => setLoading(false))
  }, [])

  const login = async (email: string, password: string) => {
    setUser(await api.post<User>('/public/auth/login', { email, password }))
  }
  const logout = async () => {
    await api.post('/public/auth/logout')
    setUser(null)
  }

  return <AuthContext value={{ user, loading, login, logout }}>{children}</AuthContext>
}

export function useAuth(): Auth {
  const auth = useContext(AuthContext)
  if (!auth) throw new Error('useAuth wymaga AuthProvider')
  return auth
}
