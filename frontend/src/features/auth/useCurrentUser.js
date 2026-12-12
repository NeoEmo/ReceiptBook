import { useSelector } from 'react-redux'
import { selectUser } from './authSlice'

/**
 * Текущий пользователь или null, если сессии нет.
 * @returns {{id: number, role: string, fullName?: string, email?: string}|null}
 */
export function useCurrentUser() {
  return useSelector(selectUser)
}
