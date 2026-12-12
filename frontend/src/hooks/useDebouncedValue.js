import { useEffect, useState } from 'react'

/**
 * Значение, которое обновляется только после паузы в вводе.
 * @param {string} value текущее значение
 * @param {number} delay задержка в миллисекундах
 * @returns {string} значение после задержки
 */
export function useDebouncedValue(value, delay = 300) {
  const [debounced, setDebounced] = useState(value)

  useEffect(() => {
    const timer = setTimeout(() => setDebounced(value), delay)

    return () => clearTimeout(timer)
  }, [value, delay])

  return debounced
}
