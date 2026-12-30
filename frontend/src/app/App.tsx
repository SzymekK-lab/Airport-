import { NavLink, Route, Routes, useNavigate } from 'react-router'
import { useAuth } from '../shared/auth'
import { canAccess } from '../shared/module'
import { Button, Loading, Page } from '../shared/ui'
import { modules } from './modules'
import { RequireAccess } from './RequireAccess'

export function App() {
  const { user, loading, logout } = useAuth()
  const navigate = useNavigate()

  if (loading) return <Loading />

  const links = modules.flatMap((m) => m.routes).filter((r) => r.label && canAccess(r, user))

  return (
    <>
      <header className="topbar">
        <NavLink to="/" className="brand">
          ZSOL
        </NavLink>
        <nav aria-label="Główna nawigacja">
          {links.map((r) => (
            <NavLink key={r.path} to={r.path} end>
              {r.label}
            </NavLink>
          ))}
        </nav>
        <div className="account">
          {user ? (
            <>
              <span>
                {user.firstName} {user.lastName}
              </span>
              <Button variant="secondary" onClick={() => logout().then(() => navigate('/'))}>
                Wyloguj
              </Button>
            </>
          ) : (
            <NavLink to="/logowanie">Zaloguj</NavLink>
          )}
        </div>
      </header>
      <main>
        <Routes>
          {modules
            .flatMap((m) => m.routes)
            .map((r) => (
              <Route key={r.path} path={r.path} element={<RequireAccess route={r}>{r.element}</RequireAccess>} />
            ))}
          <Route path="*" element={<Page title="Nie znaleziono strony">Sprawdź adres albo wróć do menu.</Page>} />
        </Routes>
      </main>
    </>
  )
}
