const GIS_SRC = 'https://accounts.google.com/gsi/client'

let scriptPromise = null
// GIS не любит повторный initialize: держим одну инициализацию на clientId,
// а обработчик ответа подменяем — страниц входа и регистрации две
let initializedClientId = null
let credentialHandler = null

function loadGoogleScript() {
  if (typeof window === 'undefined') {
    return Promise.reject(new Error('Google Identity Services доступны только в браузере'))
  }

  if (window.google?.accounts?.id) {
    return Promise.resolve(window.google)
  }

  if (!scriptPromise) {
    scriptPromise = new Promise((resolve, reject) => {
      const existing = document.querySelector(`script[src="${GIS_SRC}"]`)

      if (existing) {
        existing.addEventListener('load', () => resolve(window.google))
        existing.addEventListener('error', () => reject(new Error('Не удалось загрузить Google')))
        return
      }

      const script = document.createElement('script')
      script.src = GIS_SRC
      script.async = true
      script.defer = true
      script.onload = () => resolve(window.google)
      script.onerror = () => {
        scriptPromise = null
        reject(new Error('Не удалось загрузить Google'))
      }
      document.head.appendChild(script)
    })
  }

  return scriptPromise
}

/**
 * Рисует официальную кнопку Google в переданном контейнере.
 * @param {object} options
 * @param {HTMLElement} options.container элемент, куда вставится кнопка
 * @param {string} options.clientId OAuth client id из GET /api/auth/providers
 * @param {(idToken: string) => void} options.onCredential обработчик ID token
 * @returns {Promise<void>}
 */
export async function renderGoogleButton({ container, clientId, onCredential }) {
  const google = await loadGoogleScript()

  if (!google?.accounts?.id) {
    throw new Error('Google Identity Services недоступны')
  }

  credentialHandler = onCredential

  if (initializedClientId !== clientId) {
    google.accounts.id.initialize({
      client_id: clientId,
      callback: (response) => {
        if (response?.credential) {
          credentialHandler?.(response.credential)
        }
      },
      auto_select: false,
      cancel_on_tap_outside: true,
    })

    initializedClientId = clientId
  }

  container.replaceChildren()

  google.accounts.id.renderButton(container, {
    type: 'standard',
    theme: document.documentElement.classList.contains('dark') ? 'filled_black' : 'outline',
    size: 'large',
    text: 'continue_with',
    shape: 'rectangular',
    logo_alignment: 'left',
    locale: 'ru',
    width: 320,
  })
}
