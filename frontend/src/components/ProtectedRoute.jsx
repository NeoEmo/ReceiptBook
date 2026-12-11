import { useSelector } from 'react-redux'
import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { selectAuthStatus } from '../features/auth/authSlice'
import Spinner from './Spinner'

export default function ProtectedRoute() {
  const status = useSelector(selectAuthStatus)
  const location = useLocation()

  if (status === 'unknown') {
    return <Spinner label="Проверяем сессию…" />
  }

  if (status !== 'authenticated') {
    return (
      <Navigate
        to="/login"
        replace
        state={{ from: `${location.pathname}${location.search}` }}
      />
    )
  }

  return <Outlet />
}
