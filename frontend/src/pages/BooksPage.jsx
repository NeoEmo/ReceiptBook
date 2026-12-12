import { Link } from 'react-router-dom'
import { useGetBooksQuery } from '../api/booksApi'
import BooksTable from '../components/BooksTable'
import EmptyState from '../components/EmptyState'
import ErrorBanner from '../components/ErrorBanner'
import Pagination from '../components/Pagination'
import Spinner from '../components/Spinner'
import { useCurrentUser } from '../features/auth/useCurrentUser'
import { usePageParam } from '../hooks/usePageParam'
import { plural } from '../utils/format'

const PAGE_SIZE = 10

export default function BooksPage() {
  const [page, setPage] = usePageParam()
  const user = useCurrentUser()

  const { data, isLoading, isFetching, error, refetch } = useGetBooksQuery({
    page,
    size: PAGE_SIZE,
    sort: 'createdAt,desc',
  })

  return (
    <div>
      <div className="mb-4 flex flex-col gap-2 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <h1 className="text-2xl font-semibold text-slate-900 dark:text-slate-100">Книги рецептов</h1>
          <p className="text-sm text-slate-500 dark:text-slate-400">
            {data ? `${data.total} ${plural(data.total, 'книга', 'книги', 'книг')}` : 'Список доступных книг'}
          </p>
        </div>
        {user ? (
          <Link to="/books/new" className="btn btn-primary self-start sm:self-auto">
            Создать книгу
          </Link>
        ) : null}
      </div>

      <ErrorBanner error={error} onRetry={refetch} />

      {isLoading ? <Spinner /> : null}

      {!isLoading && !error && data?.items?.length ? (
        <div className="table-wrap">
          <BooksTable books={data.items} />
          <Pagination
            page={data.page}
            totalPages={data.totalPages}
            onChange={setPage}
            disabled={isFetching}
          />
        </div>
      ) : null}

      {!isLoading && !error && !data?.items?.length ? (
        <div className="card">
          <EmptyState
            title="Книг пока нет"
            description="Публичные книги появятся здесь, как только их создадут пользователи."
          />
        </div>
      ) : null}
    </div>
  )
}
