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
 * @param {(text: string) => void} [props.onInputChange] вызывается при вводе текста
 * @param {boolean} [props.invalid] подсветить поле как ошибочное
 */
export default function IngredientPicker({
  value,
  onChange,
  onInputChange,
  invalid = false,
  placeholder = 'Ингредиент',
}) {
  const [query, setQuery] = useState(value?.name ?? '')
  const [open, setOpen] = useState(false)
  const [createError, setCreateError] = useState('')
  const debouncedQuery = useDebouncedValue(query)

  const { data: found = [], isFetching } = useSearchIngredientsQuery(
    { q: debouncedQuery, limit: LIMIT },
    { skip: !open },
  )
  const [createIngredient, { isLoading: isCreating }] = useCreateIngredientMutation()

  // синхронизируем поле, когда ингредиент выбрали или сбросили снаружи
  useEffect(() => {
    setQuery(value?.name ?? '')
  }, [value?.id])

  const trimmed = query.trim()
  const exactMatch = found.find((ingredient) => sameName(ingredient.name, trimmed))
  const canCreate = trimmed.length > 0 && !exactMatch

  const pick = (ingredient) => {
    onChange(ingredient)
    onInputChange?.(ingredient.name)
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

  const handleBlur = () => {
    // если текст точно совпал с ингредиентом из справочника — подставляем его
    if (!value && exactMatch) {
      pick(exactMatch)
      return
    }

    setTimeout(() => setOpen(false), 150)
  }

  const handleKeyDown = (event) => {
    if (event.key === 'Escape') {
      setOpen(false)
      return
    }

    if (event.key === 'Enter' && open) {
      const target = exactMatch ?? found[0]

      if (target) {
        event.preventDefault()
        pick(target)
      }
    }
  }

  return (
    <div className="relative">
      <input
        className={`input ${invalid ? 'input-invalid' : ''}`}
        type="text"
        autoComplete="off"
        placeholder={placeholder}
        aria-invalid={invalid || undefined}
        value={query}
        onChange={(event) => {
          const next = event.target.value
          setQuery(next)
          setOpen(true)
          onInputChange?.(next)

          if (value) {
            onChange(null)
          }
        }}
        onFocus={() => setOpen(true)}
        onBlur={handleBlur}
        onKeyDown={handleKeyDown}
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
