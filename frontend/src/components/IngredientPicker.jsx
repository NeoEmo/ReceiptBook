import { useEffect, useState } from 'react'
import { useCreateIngredientMutation, useSearchIngredientsQuery } from '../api/dictionariesApi'
import { useDebouncedValue } from '../hooks/useDebouncedValue'
import { getApiErrorMessage } from '../utils/errors'
import SuggestionList from './SuggestionList'

const LIMIT = 8

function sameName(left, right) {
  return left.trim().toLowerCase() === right.trim().toLowerCase()
}

/**
 * Выбор одного ингредиента с поиском и созданием нового.
 * @param {object} props
 * @param {{id: number, name: string}|null} props.value выбранный ингредиент
 * @param {(ingredient: {id: number, name: string}|null) => void} props.onChange обработчик выбора
 */
export default function IngredientPicker({ value, onChange, placeholder = 'Ингредиент' }) {
  const [query, setQuery] = useState(value?.name ?? '')
  const [open, setOpen] = useState(false)
  const [createError, setCreateError] = useState('')
  const debouncedQuery = useDebouncedValue(query)

  const { data: found = [], isFetching } = useSearchIngredientsQuery(
    { q: debouncedQuery, limit: LIMIT },
    { skip: !open },
  )
  const [createIngredient, { isLoading: isCreating }] = useCreateIngredientMutation()

  // если значение поменяли снаружи (например, сброс формы) — синхронизируем поле
  useEffect(() => {
    setQuery(value?.name ?? '')
  }, [value?.id, value?.name])

  const trimmed = query.trim()
  const exactMatch = found.some((ingredient) => sameName(ingredient.name, trimmed))
  const canCreate = trimmed.length > 0 && !exactMatch

  const pick = (ingredient) => {
    onChange(ingredient)
    setQuery(ingredient.name)
    setOpen(false)
  }

  const handleCreate = async () => {
    setCreateError('')

    try {
      const created = await createIngredient(trimmed).unwrap()
      pick(created)
    } catch (apiError) {
      if (apiError?.status === 409) {
        const existing = found.find((ingredient) => sameName(ingredient.name, trimmed))
        if (existing) {
          pick(existing)
          return
        }
      }
      setCreateError(getApiErrorMessage(apiError))
    }
  }

  return (
    <div className="relative">
      <input
        className="input"
        type="text"
        autoComplete="off"
        placeholder={placeholder}
        value={query}
        onChange={(event) => {
          setQuery(event.target.value)
          setOpen(true)
          if (value) {
            onChange(null)
          }
        }}
        onFocus={() => setOpen(true)}
        onBlur={() => setTimeout(() => setOpen(false), 150)}
        onKeyDown={(event) => {
          if (event.key === 'Escape') {
            setOpen(false)
          }
        }}
      />

      {open ? (
        <SuggestionList
          isFetching={isFetching}
          emptyText={trimmed ? undefined : 'Введите название, чтобы найти ингредиент'}
          createLabel={canCreate ? trimmed : undefined}
          onCreate={handleCreate}
          isCreating={isCreating}
        >
          {found.map((ingredient) => (
            <button
              key={ingredient.id}
              type="button"
              className="block w-full px-3 py-2 text-left text-sm hover:bg-slate-50 dark:hover:bg-slate-800"
              onMouseDown={(event) => event.preventDefault()}
              onClick={() => pick(ingredient)}
            >
              {ingredient.name}
            </button>
          ))}
        </SuggestionList>
      ) : null}

      {createError ? (
        <p className="mt-1 text-xs text-red-600 dark:text-red-400">{createError}</p>
      ) : null}
    </div>
  )
}
