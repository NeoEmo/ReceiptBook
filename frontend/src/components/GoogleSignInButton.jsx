import { useCallback, useEffect, useRef, useState } from 'react'
import { useGetAuthProvidersQuery } from '../api/authApi'
import { renderGoogleButton } from '../features/auth/google'

/**
 * Кнопка «Войти через Google».
 * Показывается только если бэкенд отдал clientId в GET /api/auth/providers;
 * пока эндпоинта нет, компонент не рендерит ничего.
 */
export default function GoogleSignInButton({ onCredential, disabled = false }) {
  const { data } = useGetAuthProvidersQuery()
  const clientId = data?.google?.clientId
  const containerRef = useRef(null)
  const [scriptFailed, setScriptFailed] = useState(false)

  const handleCredential = useCallback(
    (idToken) => {
      if (!disabled) {
        onCredential(idToken)
      }
    },
    [disabled, onCredential],
  )

  useEffect(() => {
    if (!clientId || !containerRef.current) {
      return undefined
    }

    let cancelled = false

    renderGoogleButton({
      container: containerRef.current,
      clientId,
      onCredential: handleCredential,
    }).catch(() => {
      if (!cancelled) {
        setScriptFailed(true)
      }
    })

    return () => {
      cancelled = true
    }
  }, [clientId, handleCredential])

  if (!clientId) {
    return null
  }

  if (scriptFailed) {
    return (
      <p className="text-xs text-slate-500 dark:text-slate-400">
        Не удалось загрузить кнопку Google. Обновите страницу или войдите по email.
      </p>
    )
  }

  return (
    <div className="mt-5">
      <div className="flex items-center gap-3 text-xs uppercase tracking-wide text-slate-400 dark:text-slate-500">
        <span className="h-px flex-1 bg-slate-200 dark:bg-slate-800" />
        или
        <span className="h-px flex-1 bg-slate-200 dark:bg-slate-800" />
      </div>
      <div ref={containerRef} className="mt-4 flex justify-center" />
    </div>
  )
}
