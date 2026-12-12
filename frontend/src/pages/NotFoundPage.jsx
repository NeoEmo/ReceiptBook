import { Link } from 'react-router-dom'
import { useDocumentTitle } from '../hooks/useDocumentTitle'

export default function NotFoundPage() {
  useDocumentTitle('Страница не найдена')

  return (
    <div className="card">
      <div className="card-body text-center">
        <p className="text-5xl font-semibold text-slate-300 dark:text-slate-700">404</p>
        <h1 className="mt-2 text-xl font-semibold text-slate-900 dark:text-slate-100">
          Страница не найдена
        </h1>
        <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
          Такой страницы нет или она была удалена.
        </p>
        <Link to="/" className="btn btn-primary mt-5">
          К списку книг
        </Link>
      </div>
    </div>
  )
}
