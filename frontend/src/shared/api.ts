export class ApiError extends Error {
  constructor(
    readonly status: number,
    message: string,
    /** Błędy walidacji: nazwa pola i komunikat. */
    readonly fields: Record<string, string> = {},
    readonly correlationId?: string,
  ) {
    super(message)
  }
}

function csrfToken(): string {
  const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]+)/)
  return match ? decodeURIComponent(match[1]!) : ''
}

async function send(method: string, path: string, body?: unknown): Promise<Response> {
  let response: Response
  try {
    response = await fetch(`/api/v1${path}`, {
      method,
      headers: {
        ...(body === undefined ? {} : { 'Content-Type': 'application/json' }),
        ...(method === 'GET' ? {} : { 'X-XSRF-TOKEN': csrfToken() }),
      },
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    throw new ApiError(0, 'Brak połączenia z serwerem. Spróbuj ponownie za chwilę.')
  }
  if (!response.ok) {
    const error = await response.json().catch(() => null)
    throw new ApiError(
      response.status,
      error?.message ?? 'Serwer nie odpowiedział poprawnie. Spróbuj ponownie.',
      error?.fields,
      error?.correlationId,
    )
  }
  return response
}

async function json<T>(method: string, path: string, body?: unknown): Promise<T> {
  const response = await send(method, path, body)
  return (response.status === 204 ? undefined : await response.json()) as T
}

/** Ścieżkę podawaj bez /api/v1, np. api.get<Airport[]>('/public/airports'). */
export const api = {
  get: <T>(path: string) => json<T>('GET', path),
  post: <T>(path: string, body?: unknown) => json<T>('POST', path, body),
  put: <T>(path: string, body?: unknown) => json<T>('PUT', path, body),
  patch: <T>(path: string, body?: unknown) => json<T>('PATCH', path, body),
  delete: <T>(path: string) => json<T>('DELETE', path),
  /** Pliki, np. karta pokładowa w PDF. */
  blob: async (path: string) => (await send('GET', path)).blob(),
}
