import { useState, type FormEvent } from 'react'
import { useLocation, useNavigate } from 'react-router'
import { useAuth } from '../../shared/auth'
import { Button, ErrorMessage, Field, Page } from '../../shared/ui'

export function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const from = (useLocation().state as { from?: string } | null)?.from ?? '/'
  const [error, setError] = useState<Error | null>(null)
  const [busy, setBusy] = useState(false)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    setBusy(true)
    setError(null)
    try {
      await login(String(form.get('email')), String(form.get('password')))
      navigate(from, { replace: true })
    } catch (e) {
      setError(e as Error)
      setBusy(false)
    }
  }

  return (
    <Page title="Logowanie">
      <form className="card form" onSubmit={submit}>
        {error && <ErrorMessage error={error} />}
        <Field label="E-mail" name="email" type="email" autoComplete="username" required />
        <Field label="Hasło" name="password" type="password" autoComplete="current-password" required />
        <Button type="submit" disabled={busy}>
          Zaloguj się
        </Button>
      </form>
    </Page>
  )
}
