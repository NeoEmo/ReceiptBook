import { describe, expect, it } from 'vitest'
import { recipeMeta } from './recipe'

describe('recipeMeta', () => {
  it('собирает категорию, сложность, время и дату обновления', () => {
    const meta = recipeMeta({
      category: { id: 1, name: 'Супы' },
      difficulty: 'EASY',
      time: 20,
      updatedAt: '2026-12-11 22:59:00',
    })

    expect(meta).toBe('Супы · Легко · 20 мин · обновлён 11.12.2026 22:59')
  })

  it('подставляет заглушки для пустых полей', () => {
    expect(recipeMeta({ time: 0 })).toBe('Без категории · Не указано · 0 мин')
  })

  it('не добавляет дату, если её нет', () => {
    expect(recipeMeta({ category: { name: 'Выпечка' }, difficulty: 'HARD', time: 60 })).toBe(
      'Выпечка · Сложно · 60 мин',
    )
  })

  it('возвращает пустую строку без рецепта', () => {
    expect(recipeMeta(null)).toBe('')
  })
})
