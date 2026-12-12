function ChevronIcon() {
  return (
    <svg
      viewBox="0 0 20 20"
      aria-hidden="true"
      className="pointer-events-none absolute right-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500 dark:text-slate-400"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <path d="M6 8l4 4 4-4" />
    </svg>
  )
}

/**
 * Нативный `<select>` в общем стиле: убираем стрелку браузера и рисуем свою,
 * чтобы вид совпадал в Chrome/Edge, Safari и Firefox. Мобильные пикеры не меняются.
 * @param {object} props
 * @param {string} [props.className] классы обёртки (ширина и т.п.)
 * @param {boolean} [props.invalid] подсветить поле как ошибочное
 */
export default function SelectInput({ className = '', invalid = false, children, ...rest }) {
  return (
    <div className={`relative ${className}`}>
      <select
        className={`input appearance-none pr-10 ${invalid ? 'input-invalid' : ''}`}
        aria-invalid={invalid || undefined}
        {...rest}
      >
        {children}
      </select>
      <ChevronIcon />
    </div>
  )
}
