import { describe, expect, it } from 'vitest'
import { tagPath } from './links'

describe('tagPath', () => {
  it('по умолчанию ведёт на вкладку книг без параметра tab', () => {
    expect(tagPath({ id: 3 })).toBe('/tags/3')
  })

  it('не добавляет название тега в URL', () => {
    expect(tagPath({ id: 3, title: 'Быстро' })).toBe('/tags/3')
  })

  it('для вкладки рецептов выставляет tab=recipes', () => {
    expect(tagPath({ id: 3 }, 'recipes')).toBe('/tags/3?tab=recipes')
  })
})
