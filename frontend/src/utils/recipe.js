import { formatDateTime, formatMinutes } from './format'
import { difficultyLabels, labelOf } from './labels'

/**
 * Строка мета-данных рецепта для списка: категория · сложность · время · обновлён.
 * @param {object} recipe рецепт из API
 * @returns {string} готовая строка для отображения
 */
export function recipeMeta(recipe) {
  if (!recipe) {
    return ''
  }

  const parts = [
    recipe.category?.name || 'Без категории',
    labelOf(difficultyLabels, recipe.difficulty),
    formatMinutes(recipe.time),
  ]

  const updatedAt = formatDateTime(recipe.updatedAt)

  if (updatedAt !== '—') {
    parts.push(`обновлён ${updatedAt}`)
  }

  return parts.join(' · ')
}
