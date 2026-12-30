import { useId, type ButtonHTMLAttributes, type InputHTMLAttributes, type ReactNode } from 'react'
import { ApiError } from './api'

export function Page({ title, children }: { title: string; children: ReactNode }) {
  return (
    <section className="page">
      <h1>{title}</h1>
      {children}
    </section>
  )
}

export function Button({
  variant = 'primary',
  type = 'button',
  ...rest
}: ButtonHTMLAttributes<HTMLButtonElement> & { variant?: 'primary' | 'secondary' }) {
  return <button type={type} className={`button ${variant}`} {...rest} />
}

export function Field({
  label,
  error,
  ...rest
}: InputHTMLAttributes<HTMLInputElement> & { label: string; error?: string }) {
  const id = useId()
  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      <input id={id} aria-invalid={!!error} aria-describedby={error ? `${id}-error` : undefined} {...rest} />
      {error && (
        <p id={`${id}-error`} className="field-error">
          {error}
        </p>
      )}
    </div>
  )
}

export function Table<T>({
  rows,
  rowKey,
  columns,
  empty,
}: {
  rows: T[]
  rowKey: (row: T) => string
  columns: { header: string; cell: (row: T) => ReactNode }[]
  empty: string
}) {
  if (rows.length === 0) return <p className="muted">{empty}</p>
  return (
    <div className="table-scroll">
      <table>
        <thead>
          <tr>
            {columns.map((c) => (
              <th key={c.header}>{c.header}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr key={rowKey(row)}>
              {columns.map((c) => (
                <td key={c.header}>{c.cell(row)}</td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

export function Loading() {
  return (
    <p role="status" className="muted">
      Wczytywanie…
    </p>
  )
}

export function ErrorMessage({ error }: { error: Error }) {
  return (
    <div role="alert" className="alert error">
      {error.message}
      {error instanceof ApiError && error.status >= 500 && error.correlationId && (
        <small>Identyfikator zgłoszenia: {error.correlationId}</small>
      )}
    </div>
  )
}

export function Success({ children }: { children: ReactNode }) {
  return (
    <div role="status" className="alert success">
      {children}
    </div>
  )
}
