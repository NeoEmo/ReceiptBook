import { Link, Outlet } from 'react-router-dom'
import ThemeToggle from '../features/theme/ThemeToggle'

export default function Layout() {
  return (
    <div className="flex min-h-screen flex-col">
      <header className="border-b border-slate-200 bg-white dark:border-slate-800 dark:bg-slate-900">
        <div className="mx-auto flex w-full max-w-6xl items-center justify-between px-4 py-3 sm:px-6 lg:px-8">
          <Link
            to="/"
            className="text-lg font-semibold text-slate-900 hover:text-slate-900 dark:text-slate-100 dark:hover:text-white"
          >
            ReceiptBook
          </Link>
          <nav className="flex items-center gap-4 text-sm">
            <Link to="/">Книги</Link>
            <ThemeToggle />
          </nav>
        </div>
      </header>

      <main className="mx-auto w-full max-w-6xl flex-1 px-4 py-6 sm:px-6 lg:px-8">
        <Outlet />
      </main>

      <footer className="border-t border-slate-200 py-4 text-center text-xs text-slate-500 dark:border-slate-800 dark:text-slate-400">
        ReceiptBook — учебный проект
      </footer>
    </div>
  )
}
