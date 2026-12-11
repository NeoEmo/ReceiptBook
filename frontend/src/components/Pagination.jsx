export default function Pagination({ page, totalPages, onChange, disabled = false }) {
  if (!totalPages || totalPages <= 1) {
    return null
  }

  return (
    <div className="flex flex-col gap-3 border-t border-slate-200 px-4 py-3 text-sm text-slate-600 dark:border-slate-800 dark:text-slate-400 sm:flex-row sm:items-center sm:justify-between">
      <span>
        Страница {page} из {totalPages}
      </span>
      <div className="flex gap-2">
        <button
          type="button"
          className="btn btn-secondary"
          disabled={disabled || page <= 1}
          onClick={() => onChange(page - 1)}
        >
          Назад
        </button>
        <button
          type="button"
          className="btn btn-secondary"
          disabled={disabled || page >= totalPages}
          onClick={() => onChange(page + 1)}
        >
          Вперёд
        </button>
      </div>
    </div>
  )
}
