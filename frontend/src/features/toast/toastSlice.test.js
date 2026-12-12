import { describe, expect, it } from 'vitest'
import reducer, { dismissToast, pushToast } from './toastSlice'

describe('toastSlice', () => {
  it('добавляет тост с успешным тоном по умолчанию', () => {
    const state = reducer(undefined, pushToast('Книга создана'))

    expect(state.items).toHaveLength(1)
    expect(state.items[0].message).toBe('Книга создана')
    expect(state.items[0].tone).toBe('success')
    expect(state.items[0].id).toBeTruthy()
  })

  it('позволяет задать тон', () => {
    const state = reducer(undefined, pushToast('Ошибка', 'error'))

    expect(state.items[0].tone).toBe('error')
  })

  it('хранит не больше трёх тостов, вытесняя самые старые', () => {
    let state = reducer(undefined, pushToast('1'))
    state = reducer(state, pushToast('2'))
    state = reducer(state, pushToast('3'))
    state = reducer(state, pushToast('4'))

    expect(state.items.map((item) => item.message)).toEqual(['2', '3', '4'])
  })

  it('удаляет тост по id', () => {
    let state = reducer(undefined, pushToast('Раз'))
    state = reducer(state, pushToast('Два'))
    const [first, second] = state.items

    state = reducer(state, dismissToast(first.id))

    expect(state.items.map((item) => item.id)).toEqual([second.id])
  })

  it('игнорирует удаление неизвестного id', () => {
    const state = reducer(undefined, pushToast('Раз'))
    const next = reducer(state, dismissToast('missing'))

    expect(next.items).toHaveLength(1)
  })
})
