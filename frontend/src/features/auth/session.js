const REFRESH_LOCK = 'receiptbook:refresh'
const REFRESH_URL = '/api/auth/refresh'

let refreshPromise = null

// Кросс-табовый lock: ротация refresh-токена должна идти строго по одному запросу,
// иначе второй запрос пришлёт уже использованный токен и сервер отзовёт всю сессию
function withRefreshLock(run) {
  if (typeof navigator !== 'undefined' && navigator.locks?.request) {
    return navigator.locks.request(REFRESH_LOCK, run)
  }

  return run()
}

async function requestRefresh() {
  const response = await fetch(REFRESH_URL, {
    method: 'POST',
    credentials: 'include',
  })

  if (!response.ok) {
    return null
  }

  const data = await response.json()
  return data?.token ?? null
}

/**
 * Обновляет access-токен по refresh-cookie.
 * Один общий запрос на вкладку: параллельные вызовы ждут один и тот же промис.
 * @returns {Promise<string|null>} новый access-токен или null, если сессии нет
 */
export function refreshAccessToken() {
  if (!refreshPromise) {
    refreshPromise = withRefreshLock(requestRefresh)
      .catch(() => null)
      .finally(() => {
        refreshPromise = null
      })
  }

  return refreshPromise
}
