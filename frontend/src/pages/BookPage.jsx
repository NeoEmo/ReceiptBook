import { Link, useParams } from 'react-router-dom'
import { useGetBookQuery } from '../api/booksApi'
import { useGetRecipesQuery } from '../api/recipesApi'
import EmptyState from '../components/EmptyState'
import ErrorBanner from '../components/ErrorBanner'
import Pagination from '../components/Pagination'
import RecipesTable from '../components/RecipesTable'
import Spinner from '../components/Spinner'
import TagList from '../components/TagList'
import { usePageParam } from '../hooks/usePageParam'
import { formatDateTime, plural } from '../utils/format'
import { labelOf, visibilityLabels } from '../utils/labels'

const PAGE_SIZE = 10

function MetaRow({ label, value }) {
  return (
    <div className="flex items-start justify-between gap-3">
      <dt className="text-slate-500 dark:text-slate-400">{label}</dt>
      <dd className="text-right font-medium text-slate-800 dark:text-slate-200">{value}</dd>
    </div>
  )
}

export default function BookPage() {
  const { id } = useParams()
  const [page, setPage] = usePageParam()

  const bookQuery = useGetBookQuery(id)
  const recipesQuery = useGetRecipesQuery(
    {
      bookId: id,
      page,
      size: PAGE_SIZE,
      sort: 'createdAt,desc',
    },
    { skip: !bookQuery.isSuccess },
  )

  if (bookQuery.isLoading) {
    return <Spinner />
  }

  if (bookQuery.error) {
    return (
      <div>
        <ErrorBanner error={bookQuery.error} onRetry={bookQuery.refetch} />
        <Link to="/" className="btn btn-secondary">
          Все книги
        </Link>
      </div>
    )
  }

  const book = bookQuery.data

  if (!book) {
    return null
  }

  return (
    <div>
      <nav
        aria-label="Хлебные крошки"
        className="mb-3 flex flex-wrap items-center gap-1 text-sm text-slate-500 dark:text-slate-400"
      >
        <Link to="/">Книги</Link>
        <span aria-hidden="true">/</span>
        <span className="text-slate-700 dark:text-slate-300">{book.title}</span>
      </nav>

      <header className="mb-6 border-b border-slate-200 dark:border-slate-800 pb-4">
        <div className="flex flex-wrap items-center gap-2">
          <h1 className="text-2xl font-semibold text-slate-900 dark:text-slate-100">{book.title}</h1>
          <span className="badge">{labelOf(visibilityLabels, book.visibility)}</span>
        </div>
        <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
          Автор: {book.authorName || '—'} · {book.recipeCount}{' '}
          {plural(book.recipeCount, 'рецепт', 'рецепта', 'рецептов')}
        </p>
      </header>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-[minmax(0,1fr)_280px]">
        <section>
          <div className="mb-3 flex items-end justify-between">
            <h2 className="text-xl font-semibold text-slate-900 dark:text-slate-100">Рецепты</h2>
          </div>

          <ErrorBanner error={recipesQuery.error} onRetry={recipesQuery.refetch} />

          {recipesQuery.isLoading ? <Spinner /> : null}

          {!recipesQuery.isLoading && !recipesQuery.error && recipesQuery.data?.items?.length ? (
            <div className="table-wrap">
              <RecipesTable recipes={recipesQuery.data.items} />
              <Pagination
                page={recipesQuery.data.page}
                totalPages={recipesQuery.data.totalPages}
                onChange={setPage}
                disabled={recipesQuery.isFetching}
              />
            </div>
          ) : null}

          {!recipesQuery.isLoading && !recipesQuery.error && !recipesQuery.data?.items?.length ? (
            <div className="card">
              <EmptyState
                title="В книге пока нет рецептов"
                description="Рецепты появятся здесь, когда автор их добавит."
              />
            </div>
          ) : null}
        </section>

        <aside>
          <div className="card lg:sticky lg:top-6">
            <div className="card-body space-y-5 text-sm">
              <div>
                <h2 className="text-base font-semibold text-slate-900 dark:text-slate-100">О книге</h2>
                <p className="mt-2 whitespace-pre-line text-slate-600 dark:text-slate-300">
                  {book.description || 'Описание не указано.'}
                </p>
              </div>

              <div>
                <h3 className="text-xs font-medium uppercase tracking-wide text-slate-500 dark:text-slate-400">Теги</h3>
                <div className="mt-2">
                  <TagList tags={book.tags} tab="books" />
                </div>
              </div>

              <dl className="space-y-2">
                <MetaRow label="Автор" value={book.authorName || '—'} />
                <MetaRow label="Видимость" value={labelOf(visibilityLabels, book.visibility)} />
                <MetaRow label="Создана" value={formatDateTime(book.createdAt)} />
                <MetaRow label="Обновлена" value={formatDateTime(book.updatedAt)} />
              </dl>
            </div>
          </div>
        </aside>
      </div>
    </div>
  )
}
