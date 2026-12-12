import { useEffect } from 'react'

const BASE_TITLE = 'ReceiptBook'

/**
 * Ставит заголовок вкладки вида «Страница — ReceiptBook» и возвращает базовый при уходе.
 * @param {string|undefined|null} title название страницы
 */
export function useDocumentTitle(title) {
  useEffect(() => {
    document.title = title ? `${title} — ${BASE_TITLE}` : BASE_TITLE

    return () => {
      document.title = BASE_TITLE
    }
  }, [title])
}
