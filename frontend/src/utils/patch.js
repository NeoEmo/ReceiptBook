/**
 * Сравнивает значения формы: примитивы, массивы и объекты (по содержимому).
 * @param {unknown} left
 * @param {unknown} right
 * @returns {boolean}
 */
export function isSameValue(left, right) {
  if (left === right) {
    return true
  }

  if (left == null || right == null) {
    return left == null && right == null
  }

  if (typeof left === 'object' && typeof right === 'object') {
    return JSON.stringify(left) === JSON.stringify(right)
  }

  return false
}

/**
 * Оставляет в наборе только те поля, которые отличаются от исходных.
 * Используется для PATCH: отправляем минимум, коллекции сравниваются целиком.
 * @param {object} initial исходное состояние записи
 * @param {object} current текущее состояние формы
 * @returns {object} набор изменённых полей
 */
export function buildPatch(initial, current) {
  const patch = {}

  Object.keys(current).forEach((key) => {
    if (!isSameValue(initial?.[key], current[key])) {
      patch[key] = current[key]
    }
  })

  return patch
}
