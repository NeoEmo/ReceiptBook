export default function EmptyState({ title = 'Пока пусто', description, action }) {
  return (
    <div className="flex flex-col items-center gap-3 px-6 py-12 text-center">
      <p className="text-base font-medium text-slate-700 ">{title}</p>
      {description ? (
        <p className="max-w-md text-sm text-slate-500 ">{description}</p>
      ) : null}
      {action}
    </div>
  )
}
