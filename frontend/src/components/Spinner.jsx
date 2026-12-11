export default function Spinner({ label = 'Загрузка…' }) {
  return (
    <div className="flex items-center justify-center gap-3 py-12 text-sm text-slate-500 dark:text-slate-400">
      <span className="h-5 w-5 animate-spin rounded-full border-2 border-slate-300 border-t-sky-700 dark:border-slate-700 dark:border-t-sky-400" />
      <span>{label}</span>
    </div>
  )
}
