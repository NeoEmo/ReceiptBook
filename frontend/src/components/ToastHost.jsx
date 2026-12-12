import { useEffect } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { dismissToast, selectToasts } from '../features/toast/toastSlice'

const TONE_CLASSES = {
  success:
    'border-emerald-200 bg-emerald-50 text-emerald-900 dark:border-emerald-900/60 dark:bg-emerald-950/80 dark:text-emerald-100',
  error:
    'border-red-200 bg-red-50 text-red-900 dark:border-red-900/60 dark:bg-red-950/80 dark:text-red-100',
  info: 'border-sky-200 bg-sky-50 text-sky-900 dark:border-sky-900/60 dark:bg-sky-950/80 dark:text-sky-100',
}

const AUTO_DISMISS_MS = 3000

function ToastItem({ toast }) {
  const dispatch = useDispatch()

  useEffect(() => {
    const timer = setTimeout(() => dispatch(dismissToast(toast.id)), AUTO_DISMISS_MS)

    return () => clearTimeout(timer)
  }, [dispatch, toast.id])

  return (
    <div
      role="status"
      className={`toast ${TONE_CLASSES[toast.tone] ?? TONE_CLASSES.success}`}
    >
      <p className="flex-1">{toast.message}</p>
      <button
        type="button"
        aria-label="Закрыть уведомление"
        className="-mr-1 shrink-0 rounded px-1 text-base leading-none opacity-60 transition-opacity hover:opacity-100 focus:outline-none focus-visible:ring-2 focus-visible:ring-current"
        onClick={() => dispatch(dismissToast(toast.id))}
      >
        ×
      </button>
    </div>
  )
}

export default function ToastHost() {
  const toasts = useSelector(selectToasts)

  if (!toasts.length) {
    return null
  }

  return (
    <div
      aria-live="polite"
      aria-atomic="false"
      className="pointer-events-none fixed bottom-4 right-4 z-50 flex w-[min(20rem,calc(100vw-2rem))] flex-col gap-2"
    >
      {toasts.map((toast) => (
        <div key={toast.id} className="pointer-events-auto">
          <ToastItem toast={toast} />
        </div>
      ))}
    </div>
  )
}
