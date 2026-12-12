let nextKey = 0

function createKey() {
  nextKey += 1
  return `row-${nextKey}`
}

/**
 * Пустая форма рецепта.
 * @param {number|string|null} bookId книга, в которой создаётся рецепт
 * @returns {object} состояние формы
 */
export function emptyRecipeForm(bookId = '') {
  return {
    title: '',
    description: '',
    time: '',
    portions: '',
    calories: '',
    sources: '',
    categoryId: '',
    difficulty: '',
    cuisine: '',
    tags: [],
    steps: [{ key: createKey(), description: '' }],
    ingredients: [],
  }
}

/**
 * Заполняет форму данными рецепта из API.
 * @param {object} recipe рецепт
 * @returns {object} состояние формы
 */
export function recipeToForm(recipe) {
  return {
    title: recipe.title ?? '',
    description: recipe.description ?? '',
    time: recipe.time ?? '',
    portions: recipe.portions ?? '',
    calories: recipe.calories ?? '',
    sources: recipe.sources ?? '',
    categoryId: recipe.category?.id ? String(recipe.category.id) : '',
    difficulty: recipe.difficulty ?? '',
    cuisine: recipe.cuisine ?? '',
    tags: recipe.tags ?? [],
    steps: (recipe.steps ?? []).map((step) => ({
      key: createKey(),
      description: step.description ?? '',
    })),
    ingredients: (recipe.ingredients ?? []).map((ingredient) => ({
      key: createKey(),
      ingredientId: ingredient.ingredientId ?? null,
      name: ingredient.ingredientName ?? '',
      amount: ingredient.amount ?? '',
      unit: ingredient.unit ?? 'GRAM',
    })),
  }
}

/**
 * Преобразует форму в тело запроса. Пустые строки становятся null, числа — числами.
 * @param {object} form состояние формы
 * @param {number|string|null} bookId книга для POST (в PATCH книга не передаётся)
 * @returns {object} тело запроса
 */
export function recipeFormToPayload(form, bookId = null) {
  const payload = {
    title: form.title.trim(),
    description: form.description.trim() || null,
    categoryId: form.categoryId ? Number(form.categoryId) : null,
    difficulty: form.difficulty || null,
    cuisine: form.cuisine || null,
    portions: form.portions === '' || form.portions === null ? null : Number(form.portions),
    calories: form.calories === '' || form.calories === null ? null : Number(form.calories),
    time: form.time === '' || form.time === null ? null : Number(form.time),
    sources: form.sources.trim() || null,
    tagIds: form.tags.map((tag) => tag.id).sort((left, right) => left - right),
    steps: form.steps
      .map((step) => step.description.trim())
      .filter(Boolean)
      .map((description) => ({ description })),
    ingredients: form.ingredients
      .filter((ingredient) => ingredient.ingredientId)
      .map((ingredient) => ({
        ingredientId: ingredient.ingredientId,
        amount: Number(ingredient.amount),
        unit: ingredient.unit,
      })),
  }

  if (bookId) {
    payload.bookId = Number(bookId)
  }

  return payload
}

/**
 * Проверяет форму перед отправкой.
 * @param {object} form состояние формы
 * @returns {string} текст ошибки или пустая строка
 */
export function validateRecipeForm(form) {
  if (!form.title.trim()) {
    return 'Название не может быть пустым'
  }

  const time = Number(form.time)

  if (form.time === '' || !Number.isInteger(time) || time < 1) {
    return 'Укажите время приготовления в минутах (целое число от 1)'
  }

  if (form.portions !== '' && (!Number.isInteger(Number(form.portions)) || Number(form.portions) < 1)) {
    return 'Порции — целое число от 1'
  }

  if (form.calories !== '' && (!Number.isInteger(Number(form.calories)) || Number(form.calories) < 0)) {
    return 'Калории — целое число от 0'
  }

  for (const ingredient of form.ingredients) {
    if (!ingredient.ingredientId) {
      if (String(ingredient.amount).trim() !== '') {
        return 'Выберите ингредиент из списка или удалите строку'
      }
      continue
    }

    const amount = Number(ingredient.amount)

    if (!ingredient.amount || Number.isNaN(amount) || amount <= 0) {
      return `Укажите количество для ингредиента «${ingredient.name || 'без названия'}»`
    }

    if (!ingredient.unit) {
      return `Выберите единицу измерения для ингредиента «${ingredient.name || 'без названия'}»`
    }
  }

  return ''
}

/**
 * Меняет местами строку списка с соседней.
 * @param {Array} items список строк формы
 * @param {number} index индекс строки
 * @param {number} direction -1 вверх, 1 вниз
 * @returns {Array} новый список
 */
export function moveItem(items, index, direction) {
  const target = index + direction

  if (target < 0 || target >= items.length) {
    return items
  }

  const next = [...items]
  const [item] = next.splice(index, 1)
  next.splice(target, 0, item)

  return next
}

/**
 * Новая пустая строка ингредиента.
 * @returns {object} строка формы
 */
export function emptyIngredientRow() {
  return { key: createKey(), ingredientId: null, name: '', amount: '', unit: 'GRAM' }
}

/**
 * Новая пустая строка шага.
 * @returns {object} строка формы
 */
export function emptyStepRow() {
  return { key: createKey(), description: '' }
}
