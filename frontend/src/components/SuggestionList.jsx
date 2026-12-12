export default function SuggestionList({
  isFetching,
  emptyText,
  createLabel,
  onCreate,
  isCreating = false,
  children,
}) {
  return (
    <div className="absolute z-20 mt-1 max-h-64 w-full overflow-auto rounded-md border border-slate-200 bg-white py-1 shadow-lg dark:border-slate-700 dark:bg-slate-900">
      {isFetching ? (
        <p className="px-3 py-2 text-xs text-slate-500 dark:text-slate-400">Поиск…</p>
      ) : null}

      {children}

      {emptyText ? (
        <p className="px-3 py-2 text-xs text-slate-500 dark:text-slate-400">{emptyText}</p>
      ) : null}

      {createLabel ? (
        <button
          type="button"
          className="flex w-full items-center gap-2 px-3 py-2 text-left text-sm text-sky-700 hover:bg-slate-50 disabled:opacity-60 dark:text-sky-400 dark:hover:bg-slate-800"
          onClick={onCreate}
          disabled={isCreating}
        >
          {isCreating ? 'Создаём…' : `Создать «${createLabel}»`}
        </button>
      ) : null}
    </div>
  )
}
