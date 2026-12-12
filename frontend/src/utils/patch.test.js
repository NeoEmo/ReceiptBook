import { describe, expect, it } from 'vitest'
import { buildPatch, isSameValue } from './patch'

describe('isSameValue', () => {
  it('сравнивает примитивы', () => {
    expect(isSameValue('a', 'a')).toBe(true)
    expect(isSameValue(1, '1')).toBe(false)
  })

  it('сравнивает null и undefined как пустые значения', () => {
    expect(isSameValue(null, undefined)).toBe(true)
    expect(isSameValue(null, '')).toBe(false)
  })

  it('сравнивает массивы и объекты по содержимому', () => {
    expect(isSameValue([1, 2], [1, 2])).toBe(true)
    expect(isSameValue([1, 2], [2, 1])).toBe(false)
    expect(isSameValue({ a: 1 }, { a: 1 })).toBe(true)
    expect(isSameValue({ a: 1 }, { a: 2 })).toBe(false)
  })
})

describe('buildPatch', () => {
  const initial = {
    title: 'Книга',
    description: null,
    visibility: 'PUBLIC',
    tagIds: [1, 2],
  }

  it('не отправляет ничего, если форма не изменилась', () => {
    expect(buildPatch(initial, { ...initial })).toEqual({})
  })

  it('отправляет только изменённые скалярные поля', () => {
    expect(buildPatch(initial, { ...initial, title: 'Новое название' })).toEqual({
      title: 'Новое название',
    })
  })

  it('сравнивает коллекции целиком', () => {
    expect(buildPatch(initial, { ...initial, tagIds: [1, 2, 3] })).toEqual({ tagIds: [1, 2, 3] })
  })

  it('считает удаление значения изменением', () => {
    expect(buildPatch(initial, { ...initial, description: '' })).toEqual({ description: '' })
  })

  it('работает без исходного состояния', () => {
    expect(buildPatch(null, { title: 'Книга' })).toEqual({ title: 'Книга' })
  })
})
