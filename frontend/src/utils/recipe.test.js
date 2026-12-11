import { describe, expect, it } from 'vitest'
import { ingredientAmount, recipeMeta } from './recipe'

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

describe('ingredientAmount', () => {
  it('показывает количество и единицу по enum', () => {
    expect(ingredientAmount({ amount: 3, unit: 'PIECE' })).toBe('3 шт')
  })

  it('использует подпись единицы, если бэкенд её прислал', () => {
    expect(ingredientAmount({ amount: 230, unit: 'GRAM', unitLabel: 'г' })).toBe('230 г')
  })

  it('округляет дробное количество по-русски', () => {
    expect(ingredientAmount({ amount: 0.5, unit: 'TEASPOON' })).toBe('0,5 ч. л.')
  })

  it('оставляет только число, если единицы нет', () => {
    expect(ingredientAmount({ amount: 5 })).toBe('5')
  })

  it('возвращает пустую строку без ингредиента', () => {
    expect(ingredientAmount(null)).toBe('')
  })
})
