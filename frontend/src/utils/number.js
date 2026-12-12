/**
 * Разбирает число, введённое человеком: понимает запятую как десятичный разделитель
 * и игнорирует пробелы (в том числе неразрывные).
 * @param {string|number|null|undefined} value введённое значение
 * @returns {number|null} число, null для пустой строки или NaN для мусора
 */
export function parseDecimal(value) {
  if (value === null || value === undefined) {
    return null
  }

  const normalized = String(value)
    .replace(/\s+/g, '')
    .replace(',', '.')

  if (!normalized) {
    return null
  }

  // «1/2» или «3/4» — как часто пишут в кулинарных рецептах
  const fraction = normalized.match(/^(\d+(?:\.\d+)?)\/(\d+(?:\.\d+)?)$/)

  if (fraction) {
    const denominator = Number(fraction[2])

    if (denominator === 0) {
      return Number.NaN
    }

    return Number(fraction[1]) / denominator
  }

  const parsed = Number(normalized)

  return Number.isFinite(parsed) ? parsed : Number.NaN
}

/**
 * Целое число из ввода или null, если поле пустое.
 * @param {string|number|null|undefined} value введённое значение
 * @returns {number|null} целое число или NaN
 */
export function parseInteger(value) {
  const parsed = parseDecimal(value)

  if (parsed === null) {
    return null
  }

  return Number.isInteger(parsed) ? parsed : Number.NaN
}
