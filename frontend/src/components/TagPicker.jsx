import { useState } from 'react'
import { useCreateTagMutation, useSearchTagsQuery } from '../api/dictionariesApi'
import { useDebouncedValue } from '../hooks/useDebouncedValue'
import { getApiErrorMessage } from '../utils/errors'
import SuggestionList from './SuggestionList'

const LIMIT = 8

function sameTitle(left, right) {
  return left.trim().toLowerCase() === right.trim().toLowerCase()
}

/**
 * Мультивыбор тегов с поиском и созданием отсутствующего тега.
 * @param {object} props
 * @param {Array<{id: number, title: string}>} props.value выбранные теги
 * @param {(tags: Array<{id: number, title: string}>) => void} props.onChange обработчик выбора
 */
export default function TagPicker({ value = [], onChange, error }) {
  const [query, setQuery] = useState('')
  const [open, setOpen] = useState(false)
  const [createError, setCreateError] = useState('')
  const debouncedQuery = useDebouncedValue(query)

  const { data: found = [], isFetching } = useSearchTagsQuery(
    { q: debouncedQuery, limit: LIMIT },
    { skip: !open },
  )
  const [createTag, { isLoading: isCreating }] = useCreateTagMutation()

  const selectedIds = new Set(value.map((tag) => tag.id))
  const suggestions = found.filter((tag) => !selectedIds.has(tag.id))
  const trimmed = query.trim()
  const exactMatch = found.some((tag) => sameTitle(tag.title, trimmed))
  const canCreate = trimmed.length > 0 && !exactMatch

  const add = (tag) => {
    if (!selectedIds.has(tag.id)) {
      onChange([...value, tag])
    }
    setQuery('')
    setOpen(false)
  }

  const remove = (id) => {
    onChange(value.filter((tag) => tag.id !== id))
  }

  const handleCreate = async () => {
    setCreateError('')

    try {
      const created = await createTag(trimmed).unwrap()
      add(created)
    } catch (apiError) {
      // 409 значит, что тег уже существует — ищем и подставляем его
      if (apiError?.status === 409) {
        const existing = found.find((tag) => sameTitle(tag.title, trimmed))
        if (existing) {
          add(existing)
          return
        }
      }
      setCreateError(getApiErrorMessage(apiError))
    }
  }

  return (
    <div>
      {value.length > 0 ? (
        <div className="mb-2 flex flex-wrap gap-1">
          {value.map((tag) => (
            <span key={tag.id} className="badge badge-link gap-1">
              {tag.title}
              <button
                type="button"
                aria-label={`Убрать тег ${tag.title}`}
                className="text-sky-700 hover:text-sky-900 dark:text-sky-300 dark:hover:text-sky-100"
                onClick={() => remove(tag.id)}
              >
                ×
              </button>
            </span>
          ))}
        </div>
      ) : null}

      <div className="relative">
        <input
          className="input"
          type="text"
          autoComplete="off"
          placeholder="Начните вводить название тега"
          value={query}
          onChange={(event) => {
            setQuery(event.target.value)
            setOpen(true)
          }}
          onFocus={() => setOpen(true)}
          onBlur={() => setTimeout(() => setOpen(false), 150)}
          onKeyDown={(event) => {
            if (event.key === 'Escape') {
              setOpen(false)
            }
          }}
          aria-invalid={Boolean(error)}
        />

        {open ? (
          <SuggestionList
            isFetching={isFetching}
            emptyText={trimmed ? undefined : 'Введите название, чтобы найти тег'}
            createLabel={canCreate ? trimmed : undefined}
            onCreate={handleCreate}
            isCreating={isCreating}
          >
            {suggestions.map((tag) => (
              <button
                key={tag.id}
                type="button"
                className="block w-full px-3 py-2 text-left text-sm hover:bg-slate-50 dark:hover:bg-slate-800"
                onMouseDown={(event) => event.preventDefault()}
                onClick={() => add(tag)}
              >
                {tag.title}
              </button>
            ))}
          </SuggestionList>
        ) : null}
      </div>

      {createError ? (
        <p className="mt-1 text-xs text-red-600 dark:text-red-400">{createError}</p>
      ) : null}
      {error ? <p className="mt-1 text-xs text-red-600 dark:text-red-400">{error}</p> : null}
    </div>
  )
}
