import { useEffect, useRef } from 'react'
import { useAppDispatch, useAppSelector } from '../../app/hooks'
import {
  THEME_STORAGE_KEY,
  readStoredTheme,
  selectTheme,
  setTheme,
  toggleTheme,
} from './themeSlice'

function applyTheme(mode) {
  const root = document.documentElement
  root.classList.toggle('dark', mode === 'dark')
  root.style.colorScheme = mode

  // цвет адресной строки на мобильных подстраивается под тему
  document
    .querySelector('meta[name="theme-color"]')
    ?.setAttribute('content', mode === 'dark' ? '#020617' : '#ffffff')
}

function SunIcon() {
  return (
    <svg
      aria-hidden="true"
      className="h-4 w-4"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.5"
      viewBox="0 0 24 24"
    >
      <path
        strokeLinecap="round"
        strokeLinejoin="round"
        d="M12 3v2.25m6.364.386-1.591 1.591M21 12h-2.25m-.386 6.364-1.591-1.591M12 18.75V21m-4.773-4.227-1.591 1.591M5.25 12H3m4.227-4.773L5.636 5.636M15.75 12a3.75 3.75 0 1 1-7.5 0 3.75 3.75 0 0 1 7.5 0Z"
      />
    </svg>
  )
}

function MoonIcon() {
  return (
    <svg
      aria-hidden="true"
      className="h-4 w-4"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.5"
      viewBox="0 0 24 24"
    >
      <path
        strokeLinecap="round"
        strokeLinejoin="round"
        d="M21.752 15.002A9.72 9.72 0 0 1 18 15.75c-5.385 0-9.75-4.365-9.75-9.75 0-1.33.266-2.597.748-3.752A9.753 9.753 0 0 0 3 11.25C3 16.635 7.365 21 12.75 21a9.753 9.753 0 0 0 9.002-5.998Z"
      />
    </svg>
  )
}

export default function ThemeToggle() {
  const mode = useAppSelector(selectTheme)
  const dispatch = useAppDispatch()
  const hasExplicitChoice = useRef(Boolean(readStoredTheme()))
  const isDark = mode === 'dark'

  useEffect(() => {
    applyTheme(mode)
  }, [mode])

  useEffect(() => {
    if (hasExplicitChoice.current) {
      return undefined
    }

    const media = window.matchMedia('(prefers-color-scheme: dark)')
    const handleChange = (event) => {
      if (!hasExplicitChoice.current) {
        dispatch(setTheme(event.matches ? 'dark' : 'light'))
      }
    }

    media.addEventListener('change', handleChange)
    return () => media.removeEventListener('change', handleChange)
  }, [dispatch])

  const handleToggle = () => {
    hasExplicitChoice.current = true
    dispatch(toggleTheme())

    try {
      localStorage.setItem(THEME_STORAGE_KEY, isDark ? 'light' : 'dark')
    } catch {
      /* localStorage может быть недоступен — тема просто не сохранится */
    }
  }

  return (
    <button
      type="button"
      className="btn btn-secondary p-2"
      aria-label={isDark ? 'Включить светлую тему' : 'Включить тёмную тему'}
      title={isDark ? 'Включить светлую тему' : 'Включить тёмную тему'}
      onClick={handleToggle}
    >
      {isDark ? <SunIcon /> : <MoonIcon />}
    </button>
  )
}
