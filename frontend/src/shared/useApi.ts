import { useCallback, useEffect, useState } from 'react'
import { api } from './api'

/** Odczyt z API ze stanem ładowania i błędu. Dla path = null nic nie pobiera. */
export function useApi<T>(path: string | null) {
  const [data, setData] = useState<T | null>(null)
  const [error, setError] = useState<Error | null>(null)
  const [loading, setLoading] = useState(path !== null)
  const [version, setVersion] = useState(0)

  useEffect(() => {
    if (path === null) {
      setData(null)
      setLoading(false)
      return
    }
    let current = true
    setLoading(true)
    setError(null)
    api
      .get<T>(path)
      .then((value) => current && setData(value))
      .catch((e: Error) => current && setError(e))
      .finally(() => current && setLoading(false))
    return () => {
      current = false
    }
  }, [path, version])

  const reload = useCallback(() => setVersion((v) => v + 1), [])
  return { data, error, loading, reload }
}
