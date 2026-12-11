import { describe, expect, it } from 'vitest'
import reducer, {
  clearNotice,
  endSession,
  markAnonymous,
  setNotice,
  setSession,
  setToken,
  setUser,
} from './authSlice'

const initialState = {
  token: null,
  user: null,
  status: 'unknown',
  notice: null,
}

describe('authSlice', () => {
  it('начинает с неизвестного статуса сессии', () => {
    expect(reducer(undefined, { type: 'unknown' })).toEqual(initialState)
  })

  it('после bootstrap без cookie становится гостем', () => {
    const state = reducer(initialState, markAnonymous())

    expect(state.status).toBe('anonymous')
    expect(state.token).toBeNull()
  })

  it('setSession переводит в authenticated и сбрасывает notice', () => {
    const withNotice = reducer(initialState, setNotice('Сессия истекла'))
    const state = reducer(withNotice, setSession({ token: 'jwt', user: { id: 1 } }))

    expect(state.status).toBe('authenticated')
    expect(state.token).toBe('jwt')
    expect(state.user).toEqual({ id: 1 })
    expect(state.notice).toBeNull()
  })

  it('endSession очищает токен и пользователя, но не статус сессии', () => {
    const authenticated = reducer(initialState, setSession({ token: 'jwt', user: { id: 1 } }))
    const state = reducer(authenticated, endSession())

    expect(state.status).toBe('anonymous')
    expect(state.token).toBeNull()
    expect(state.user).toBeNull()
  })

  it('setToken обновляет токен, не трогая пользователя', () => {
    const authenticated = reducer(initialState, setSession({ token: 'old', user: { id: 1 } }))
    const state = reducer(authenticated, setToken('new'))

    expect(state.token).toBe('new')
    expect(state.user).toEqual({ id: 1 })
  })

  it('setUser подтверждает сессию и хранит профиль', () => {
    const state = reducer(initialState, setUser({ id: 2, email: 'user@example.com' }))

    expect(state.status).toBe('authenticated')
    expect(state.user.email).toBe('user@example.com')
  })

  it('notice можно показать и убрать', () => {
    const shown = reducer(initialState, setNotice('Данные для входа изменены'))
    expect(shown.notice).toBe('Данные для входа изменены')

    expect(reducer(shown, clearNotice()).notice).toBeNull()
  })
})
