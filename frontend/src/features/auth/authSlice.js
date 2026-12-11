import { createSlice } from '@reduxjs/toolkit'

const initialState = {
  token: null,
  user: null,
  // unknown — сессия ещё не проверена, anonymous — гость, authenticated — вошли
  status: 'unknown',
  // сообщение для страницы входа: почему пользователь оказался гостем
  notice: null,
}

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    setToken(state, action) {
      state.token = action.payload
    },
    setUser(state, action) {
      state.user = action.payload
      state.status = 'authenticated'
    },
    setSession(state, action) {
      state.token = action.payload.token
      state.user = action.payload.user ?? null
      state.status = 'authenticated'
      state.notice = null
    },
    endSession(state) {
      state.token = null
      state.user = null
      state.status = 'anonymous'
    },
    markAnonymous(state) {
      state.status = 'anonymous'
    },
    setNotice(state, action) {
      state.notice = action.payload
    },
    clearNotice(state) {
      state.notice = null
    },
  },
})

export const {
  setToken,
  setUser,
  setSession,
  endSession,
  markAnonymous,
  setNotice,
  clearNotice,
} = authSlice.actions

export const selectToken = (state) => state.auth.token
export const selectUser = (state) => state.auth.user
export const selectAuthStatus = (state) => state.auth.status
export const selectAuthNotice = (state) => state.auth.notice
export const selectIsAuthenticated = (state) => state.auth.status === 'authenticated'

export default authSlice.reducer
