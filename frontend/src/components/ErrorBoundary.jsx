import { Component } from 'react'

/**
 * Ловит ошибки рендера во всём дереве, чтобы вместо белого экрана показать
 * понятное сообщение и кнопку перезагрузки.
 */
export default class ErrorBoundary extends Component {
  state = { error: null }

  static getDerivedStateFromError(error) {
    return { error }
  }

  componentDidCatch(error, info) {
    // в консоли остаётся след для отладки, пользователю показываем простой текст
    console.error('Unhandled UI error', error, info)
  }

  handleReload = () => {
    window.location.reload()
  }

  render() {
    if (!this.state.error) {
      return this.props.children
    }

    return (
      <div className="mx-auto flex min-h-screen w-full max-w-xl items-center px-4">
        <div className="card w-full">
          <div className="card-body space-y-4 text-center">
            <p className="text-5xl font-semibold text-slate-300 dark:text-slate-700">!</p>
            <h1 className="text-xl font-semibold text-slate-900 dark:text-slate-100">
              Что-то сломалось
            </h1>
            <p className="text-sm text-slate-600 dark:text-slate-300">
              Интерфейс столкнулся с неожиданной ошибкой. Попробуйте перезагрузить страницу —
              данные и открытые вкладки не пострадают.
            </p>
            <div className="flex flex-wrap justify-center gap-2">
              <button type="button" className="btn btn-primary" onClick={this.handleReload}>
                Перезагрузить
              </button>
              <a href="/" className="btn btn-secondary">
                На главную
              </a>
            </div>
          </div>
        </div>
      </div>
    )
  }
}
