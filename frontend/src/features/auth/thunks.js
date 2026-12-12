import { authApi } from '../../api/authApi'
import { baseApi } from '../../api/baseApi'
import { endSession, markAnonymous, setNotice, setSession, setToken } from './authSlice'
import { markSessionReady, refreshAccessToken } from './session'

async function loadCurrentUser(dispatch) {
  const request = dispatch(authApi.endpoints.getMe.initiate(undefined, { forceRefetch: true }))

  try {
    return await request.unwrap()
  } finally {
    request.unsubscribe()
  }
}

async function restoreSession(dispatch) {
  const token = await refreshAccessToken()
  // отпускаем запросы страницы сразу после refresh: токен уже есть,
  // а профиль догрузим следом (иначе getMe сам себя заждётся)
  markSessionReady()

  if (!token) {
    dispatch(markAnonymous())
    return false
  }

  dispatch(setToken(token))

  try {
    const user = await loadCurrentUser(dispatch)
    dispatch(setSession({ token, user }))
    return true
  } catch {
    dispatch(endSession())
    return false
  }
}

// StrictMode запускает эффект дважды — второй вызов должен дождаться первого, а не ротировать cookie заново
let bootstrapPromise = null

/**
 * Восстанавливает сессию при старте приложения по refresh-cookie.
 * @returns {Promise<boolean>} удалось ли восстановить сессию
 */
export const bootstrapSession = () => (dispatch) => {
  if (!bootstrapPromise) {
    bootstrapPromise = restoreSession(dispatch).finally(() => {
      bootstrapPromise = null
      markSessionReady()
    })
  }

  return bootstrapPromise
}

export const loginWithCredentials = (credentials) => async (dispatch) => {
  const { token } = await dispatch(authApi.endpoints.login.initiate(credentials)).unwrap()
  dispatch(setToken(token))

  try {
    const user = await loadCurrentUser(dispatch)
    dispatch(setSession({ token, user }))
    // списки могли быть загружены гостем: приватные записи появятся только после сброса кэша
    dispatch(baseApi.util.resetApiState())
    return user
  } catch (error) {
    dispatch(endSession())
    throw error
  }
}

export const loginWithGoogle = (idToken) => async (dispatch) => {
  const { token } = await dispatch(authApi.endpoints.googleLogin.initiate(idToken)).unwrap()
  dispatch(setToken(token))

  try {
    const user = await loadCurrentUser(dispatch)
    dispatch(setSession({ token, user }))
    dispatch(baseApi.util.resetApiState())
    return user
  } catch (error) {
    dispatch(endSession())
    throw error
  }
}

export const registerAndLogin = (values) => async (dispatch) => {
  await dispatch(
    authApi.endpoints.register.initiate({
      fullName: values.fullName,
      email: values.email,
      password: values.password,
    }),
  ).unwrap()

  return dispatch(loginWithCredentials({ email: values.email, password: values.password }))
}

export const logoutSession = () => async (dispatch) => {
  try {
    await dispatch(authApi.endpoints.logout.initiate()).unwrap()
  } catch {
    // cookie могла уже истечь — локальную сессию всё равно очищаем
  }

  dispatch(endSession())
  dispatch(setNotice(null))
  dispatch(baseApi.util.resetApiState())
}
