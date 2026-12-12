import { useParams, useSearchParams } from 'react-router-dom'
import { useGetBooksQuery } from '../api/booksApi'
import { useGetTagQuery } from '../api/dictionariesApi'
import { useGetRecipesQuery } from '../api/recipesApi'
import BooksList from '../components/BooksList'
import EmptyState from '../components/EmptyState'
import ErrorBanner from '../components/ErrorBanner'
import Pagination from '../components/Pagination'
import RecipeList from '../components/RecipeList'
import Spinner from '../components/Spinner'
import TabNav from '../components/TabNav'
import { useDocumentTitle } from '../hooks/useDocumentTitle'
import { usePageParam } from '../hooks/usePageParam'
import { plural } from '../utils/format'

const PAGE_SIZE = 10
const TABS = [
  { key: 'books', label: 'Книги' },
  { key: 'recipes', label: 'Рецепты' },
]

export default function TagPage() {
  const { tagId } = useParams()
  const [searchParams] = useSearchParams()
  const title = searchParams.get('title')
  const activeTab = searchParams.get('tab') === 'recipes' ? 'recipes' : 'books'
  const { data: tag, error: tagError, refetch: refetchTag } = useGetTagQuery(tagId)

  const heading = tag?.title ? `#${tag.title}` : title ? `#${title}` : `Тег #${tagId}`

  useDocumentTitle(tag?.title ? `#${tag.title}` : `Тег #${tagId}`)

  const tabTo = (key) => {
    const next = new URLSearchParams(searchParams)

    if (key !== activeTab) {
      next.delete('page')
    }

    if (key === 'books') {
      next.delete('tab')
    } else {
      next.set('tab', key)
    }

    const query = next.toString()

    return `/tags/${tagId}${query ? `?${query}` : ''}`
  }

  if (tagError?.status === 404) {
    return (
      <div className="card">
        <EmptyState
          title="Тег не найден"
          description="Возможно, ссылка устарела или тег был удалён."
        />
      </div>
    )
  }

  return (
    <div>
      <div className="mb-4">
        <p className="text-sm text-slate-500 dark:text-slate-400">Тег</p>
        <h1 className="mt-1 text-2xl font-semibold text-slate-900 dark:text-slate-100">{heading}</h1>
        <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">Книги и рецепты, отмеченные этим тегом.</p>
      </div>

      {tagError ? <ErrorBanner error={tagError} onRetry={refetchTag} /> : null}

      {!tagError ? (
        <>
          <div className="mb-4">
            <TabNav
              label="Что показать"
              activeKey={activeTab}
              items={TABS.map((tab) => ({ ...tab, to: tabTo(tab.key) }))}
            />
          </div>

          {activeTab === 'books' ? <TagBooksTab tagId={tagId} /> : <TagRecipesTab tagId={tagId} />}
        </>
      ) : null}
    </div>
  )
}

function TagBooksTab({ tagId }) {
  const [page, setPage] = usePageParam()
  const { data, isLoading, isFetching, error, refetch } = useGetBooksQuery({
    tagId,
    page,
    size: PAGE_SIZE,
    sort: 'createdAt,desc',
  })

  return (
    <div>
      <ErrorBanner error={error} onRetry={refetch} />

      {isLoading ? <Spinner /> : null}

      {!isLoading && !error && data?.items?.length ? (
        <>
          <p className="mb-3 text-sm text-slate-500 dark:text-slate-400">
            {data.total} {plural(data.total, 'книга', 'книги', 'книг')} с этим тегом
          </p>
          <BooksList
            books={data.items}
            page={data.page}
            totalPages={data.totalPages}
            onPageChange={setPage}
            isFetching={isFetching}
          />
        </>
      ) : null}

      {!isLoading && !error && !data?.items?.length ? (
        <div className="card">
          <EmptyState
            title="Книг с этим тегом нет"
            description="Попробуйте вкладку «Рецепты» — возможно, тег отмечен только там."
          />
        </div>
      ) : null}
    </div>
  )
}

function TagRecipesTab({ tagId }) {
  const [page, setPage] = usePageParam()
  const { data, isLoading, isFetching, error, refetch } = useGetRecipesQuery({
    tagId,
    page,
    size: PAGE_SIZE,
    sort: 'createdAt,desc',
  })

  return (
    <div>
      <ErrorBanner error={error} onRetry={refetch} />

      {isLoading ? <Spinner /> : null}

      {!isLoading && !error && data?.items?.length ? (
        <>
          <p className="mb-3 text-sm text-slate-500 dark:text-slate-400">
            {data.total} {plural(data.total, 'рецепт', 'рецепта', 'рецептов')} с этим тегом
          </p>
          <div className="card">
            <RecipeList recipes={data.items} />
            <Pagination
              page={data.page}
              totalPages={data.totalPages}
              onChange={setPage}
              disabled={isFetching}
            />
          </div>
        </>
      ) : null}

      {!isLoading && !error && !data?.items?.length ? (
        <div className="card">
          <EmptyState
            title="Рецептов с этим тегом нет"
            description="Попробуйте вкладку «Книги» — возможно, тег отмечен только там."
          />
        </div>
      ) : null}
    </div>
  )
}
