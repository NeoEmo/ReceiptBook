import { createSlice } from '@reduxjs/toolkit'

export const THEME_STORAGE_KEY = 'receiptbook-theme'

export function readStoredTheme() {
  try {
    const stored = localStorage.getItem(THEME_STORAGE_KEY)
    return stored === 'dark' || stored === 'light' ? stored : null
  } catch {
    return null
  }
}

function readSystemTheme() {
  if (typeof window === 'undefined' || typeof window.matchMedia !== 'function') {
    return 'light'
  }

  return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light'
}

const themeSlice = createSlice({
  name: 'theme',
  initialState: {
    mode: readStoredTheme() ?? readSystemTheme(),
  },
  reducers: {
    setTheme(state, action) {
      state.mode = action.payload === 'dark' ? 'dark' : 'light'
    },
    toggleTheme(state) {
      state.mode = state.mode === 'dark' ? 'light' : 'dark'
    },
  },
})

export const { setTheme, toggleTheme } = themeSlice.actions
export const selectTheme = (state) => state.theme.mode

export default themeSlice.reducer
