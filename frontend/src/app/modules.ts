import type { ModuleDefinition } from '../shared/module'

// Moduły są znajdowane automatycznie. Nie trzeba ich tu dopisywać.
const found = import.meta.glob<{ default: ModuleDefinition }>('../modules/*/index.tsx', { eager: true })

export const modules: ModuleDefinition[] = Object.values(found)
  .map((file) => file.default)
  .sort((a, b) => a.order - b.order)
