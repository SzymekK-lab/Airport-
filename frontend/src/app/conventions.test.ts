import { readdirSync, readFileSync } from 'node:fs'
import { join } from 'node:path'
import { describe, expect, it } from 'vitest'
import { modules } from './modules'

/** Adresy ekranów należące do modułów. Zmiana wymaga zgody kierownika. */
const PATHS: Record<string, string[]> = {
  core: ['logowanie', 'rejestracja', 'odzyskiwanie-hasla', 'administracja', 'powiadomienia'],
  flights: ['loty'],
  reservations: ['', 'rezerwacje', 'profil'],
  checkin: ['odprawa', 'terminal'],
  baggage: ['bagaz', 'obsluga-naziemna'],
  staff: ['personel', 'utrzymanie'],
  security: ['bezpieczenstwo', 'uslugi', 'reklamacje'],
  dashboard: ['panel'],
}

const root = join(process.cwd(), 'src/modules')

describe('granice modułów', () => {
  it('każdy moduł używa własnych adresów', () => {
    for (const module of modules) {
      for (const route of module.routes) {
        expect(PATHS[module.id], `${module.id}: ${route.path}`).toContain(route.path.split('/')[1])
      }
    }
    const paths = modules.flatMap((m) => m.routes.map((r) => r.path))
    expect(new Set(paths).size).toBe(paths.length)
  })

  it('moduły nie importują siebie nawzajem ani katalogu app', () => {
    const errors: string[] = []
    for (const module of readdirSync(root)) {
      for (const file of readdirSync(join(root, module), { recursive: true, encoding: 'utf8' })) {
        if (!/\.tsx?$/.test(file)) continue
        const depth = file.split(/[\\/]/).length
        const source = readFileSync(join(root, module, file), 'utf8')
        for (const [, path = ''] of source.matchAll(/(?:from|import)\s*\(?\s*['"](\.[^'"]+)['"]/g)) {
          const up = path.split('/').filter((part) => part === '..').length
          if (up >= depth && !path.includes('/shared/')) errors.push(`${module}/${file}: ${path}`)
        }
      }
    }
    expect(errors).toEqual([])
  })
})
