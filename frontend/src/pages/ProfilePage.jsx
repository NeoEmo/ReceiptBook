import { useState } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { useNavigate } from 'react-router-dom'
import { useUpdateMeMutation } from '../api/authApi'
import { baseApi } from '../api/baseApi'
import FormField from '../components/FormField'
import PasswordInput from '../components/PasswordInput'
import { endSession, selectUser, setNotice, setUser } from '../features/auth/authSlice'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import { getApiErrorMessage } from '../utils/errors'
import { labelOf, roleLabels } from '../utils/labels'

export default function ProfilePage() {
  const user = useSelector(selectUser)
  const dispatch = useDispatch()
  const navigate = useNavigate()
  const [updateMe, { isLoading }] = useUpdateMeMutation()

  useDocumentTitle('Профиль')

  const [values, setValues] = useState({
    fullName: user?.fullName ?? '',
    email: user?.email ?? '',
    password: '',
    currentPassword: '',
  })
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const change = (field) => (event) => {
    setValues((previous) => ({ ...previous, [field]: event.target.value }))
    setSuccess('')
  }

  const emailChanged = values.email.trim() !== (user?.email ?? '')
  const passwordFilled = values.password !== ''
  const credentialsChanged = emailChanged || passwordFilled

  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')
    setSuccess('')

    const body = {}
    const fullName = values.fullName.trim()

    if (fullName !== (user?.fullName ?? '')) {
      if (!fullName) {
        setError('Имя не может быть пустым')
        return
      }
      body.fullName = fullName
    }

    if (emailChanged) {
      if (!values.email.trim()) {
        setError('Email не может быть пустым')
        return
      }
      body.email = values.email.trim()
    }

    if (passwordFilled) {
      if (values.password.length < 8) {
        setError('Новый пароль должен быть не короче 8 символов')
        return
      }
      body.password = values.password
    }

    if (credentialsChanged && !values.currentPassword) {
      setError('Чтобы изменить email или пароль, введите текущий пароль')
      return
    }

    if (!Object.keys(body).length) {
      setError('Изменений нет')
      return
    }

    if (credentialsChanged) {
      body.currentPassword = values.currentPassword
    }

    try {
      const updated = await updateMe(body).unwrap()

      if (credentialsChanged) {
        // бэкенд отзывает все refresh-токены, поэтому нужен повторный вход
        dispatch(endSession())
        dispatch(baseApi.util.resetApiState())
        dispatch(setNotice('Данные для входа изменены. Войдите заново.'))
        navigate('/login', { replace: true })
        return
      }

      dispatch(setUser(updated))
      setValues((previous) => ({ ...previous, password: '', currentPassword: '' }))
      setSuccess('Профиль обновлён')
    } catch (apiError) {
      setError(getApiErrorMessage(apiError))
    }
  }

  return (
    <div className="mx-auto w-full max-w-2xl">
      <div className="card">
        <div className="card-body">
          <h1 className="text-xl font-semibold text-slate-900 dark:text-slate-100">Профиль</h1>
          <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
            {labelOf(roleLabels, user?.role, 'Пользователь')}
            {user?.email ? ` · ${user.email}` : ''}
          </p>

          <form className="mt-5 space-y-4" onSubmit={handleSubmit} noValidate>
            <FormField label="Имя" htmlFor="profile-full-name" required>
              <input
                id="profile-full-name"
                className="input"
                type="text"
                autoComplete="name"
                value={values.fullName}
                onChange={change('fullName')}
              />
            </FormField>

            <FormField label="Email" htmlFor="profile-email" required>
              <input
                id="profile-email"
                className="input"
                type="email"
                autoComplete="email"
                value={values.email}
                onChange={change('email')}
              />
            </FormField>

            <FormField
              label="Новый пароль"
              htmlFor="profile-password"
              hint="Оставьте пустым, чтобы не менять. Минимум 8 символов."
            >
              <PasswordInput
                id="profile-password"
                autoComplete="new-password"
                value={values.password}
                onChange={change('password')}
              />
            </FormField>

            {credentialsChanged ? (
              <FormField
                label="Текущий пароль"
                htmlFor="profile-current-password"
                hint="Нужен для смены email или пароля."
              >
                <PasswordInput
                  id="profile-current-password"
                  autoComplete="current-password"
                  value={values.currentPassword}
                  onChange={change('currentPassword')}
                />
              </FormField>
            ) : null}

            {error ? (
              <p
                role="alert"
                className="rounded-md border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-800 dark:border-red-900/60 dark:bg-red-950/40 dark:text-red-200"
              >
                {error}
              </p>
            ) : null}

            {success ? (
              <p
                role="status"
                className="rounded-md border border-emerald-200 bg-emerald-50 px-3 py-2 text-sm text-emerald-800 dark:border-emerald-900/60 dark:bg-emerald-950/40 dark:text-emerald-200"
              >
                {success}
              </p>
            ) : null}

            <button type="submit" className="btn btn-primary" disabled={isLoading}>
              {isLoading ? 'Сохраняем…' : 'Сохранить'}
            </button>
          </form>
        </div>
      </div>
    </div>
  )
}
