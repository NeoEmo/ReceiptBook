import { getApiErrorMessage } from '../utils/errors'

export default function ErrorBanner({ error, onRetry }) {
  if (!error) {
    return null
  }

  return (
    <div
      role="alert"
      className="mb-4 flex flex-col gap-3 rounded-md border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800 dark:border-red-900/60 dark:bg-red-950/40 dark:text-red-200 sm:flex-row sm:items-center sm:justify-between"
    >
      <p>{getApiErrorMessage(error)}</p>
      {onRetry ? (
        <button type="button" className="btn btn-secondary shrink-0" onClick={onRetry}>
          Повторить
        </button>
      ) : null}
    </div>
  )
}
