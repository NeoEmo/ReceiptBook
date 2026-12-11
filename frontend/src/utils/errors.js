const STATUS_MESSAGES = {
  400: 'Проверьте введённые данные',
  401: 'Требуется вход в аккаунт',
  403: 'Недостаточно прав для этого действия',
  404: 'Не найдено или нет доступа',
  409: 'Конфликт данных: возможно, запись уже изменили',
  500: 'Ошибка на сервере',
}

export function getApiErrorMessage(error) {
  if (!error) {
    return ''
  }

  if (error.status === 'FETCH_ERROR') {
    return 'Сервер недоступен. Проверьте, что backend запущен на http://localhost:8080'
  }

  if (error.status === 'TIMEOUT_ERROR') {
    return 'Сервер не ответил вовремя. Попробуйте ещё раз'
  }

  if ('data' in error) {
    const data = error.data

    if (typeof data === 'string' && data.trim()) {
      return data
    }

    if (data && typeof data === 'object') {
      const details = Array.isArray(data.details)
        ? data.details.filter((item) => typeof item === 'string' && item.trim())
        : []
      const base = STATUS_MESSAGES[error.status] || data.message || ''

      if (details.length > 0) {
        return [base, ...details].filter(Boolean).join(': ')
      }

      if (base) {
        return base
      }
    }

    if (error.status) {
      return `Ошибка запроса (${error.status})`
    }
  }

  if (typeof error.message === 'string' && error.message.trim()) {
    return error.message
  }

  return 'Не удалось выполнить запрос'
}
