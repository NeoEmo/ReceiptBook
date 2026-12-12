import { useEffect } from 'react'

/**
 * Модалка подтверждения действия (например, удаления).
 * @param {object} props
 * @param {boolean} props.open показывать ли диалог
 * @param {string} props.title заголовок
 * @param {string} [props.description] пояснение
 * @param {string} [props.confirmLabel] подпись кнопки подтверждения
 * @param {boolean} [props.isBusy] идёт запрос
 * @param {string} [props.error] текст ошибки
 * @param {() => void} props.onConfirm подтвердить
 * @param {() => void} props.onCancel закрыть
 */
export default function ConfirmDialog({
  open,
  title,
  description,
  confirmLabel = 'Удалить',
  isBusy = false,
  error,
  onConfirm,
  onCancel,
}) {
  useEffect(() => {
    if (!open) {
      return undefined
    }

    const onKeyDown = (event) => {
      if (event.key === 'Escape') {
        onCancel()
      }
    }

    document.addEventListener('keydown', onKeyDown)

    return () => document.removeEventListener('keydown', onKeyDown)
  }, [open, onCancel])

  if (!open) {
    return null
  }

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/60 p-4"
      role="presentation"
      onClick={onCancel}
    >
      <div
        className="card w-full max-w-md"
        role="dialog"
        aria-modal="true"
        aria-labelledby="confirm-title"
        onClick={(event) => event.stopPropagation()}
      >
        <div className="card-body space-y-4">
          <h2 id="confirm-title" className="text-lg font-semibold text-slate-900 dark:text-slate-100">
            {title}
          </h2>

          {description ? (
            <p className="text-sm text-slate-600 dark:text-slate-300">{description}</p>
          ) : null}

          {error ? (
            <p
              role="alert"
              className="rounded-md border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-800 dark:border-red-900/60 dark:bg-red-950/40 dark:text-red-200"
            >
              {error}
            </p>
          ) : null}

          <div className="flex flex-wrap justify-end gap-2">
            <button type="button" className="btn btn-secondary" onClick={onCancel} disabled={isBusy}>
              Отмена
            </button>
            <button
              type="button"
              className="btn bg-red-700 text-white hover:bg-red-800 disabled:opacity-60"
              onClick={onConfirm}
              disabled={isBusy}
            >
              {isBusy ? 'Удаляем…' : confirmLabel}
            </button>
          </div>
        </div>
      </div>
    </div>
  )
}
