import { formatAmount, formatDateTime, formatMinutes } from './format'
import { difficultyLabels, labelOf, unitLabels } from './labels'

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

/**
 * Количество ингредиента вместе с единицей измерения: «230 г», «3 шт», «5».
 * @param {object} ingredient ингредиент рецепта из API
 * @returns {string} готовое количество для отображения
 */
export function ingredientAmount(ingredient) {
  if (!ingredient) {
    return ''
  }

  const amount = formatAmount(ingredient.amount)
  const unit = ingredient.unitLabel || labelOf(unitLabels, ingredient.unit, '')

  return [amount, unit].filter(Boolean).join(' ')
}
