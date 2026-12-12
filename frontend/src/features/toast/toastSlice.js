import { createSlice, nanoid } from '@reduxjs/toolkit'

const MAX_TOASTS = 3

const initialState = {
  items: [],
}

const toastSlice = createSlice({
  name: 'toast',
  initialState,
  reducers: {
    pushToast: {
      reducer(state, action) {
        state.items.push(action.payload)

        if (state.items.length > MAX_TOASTS) {
          state.items.splice(0, state.items.length - MAX_TOASTS)
        }
      },
      prepare(message, tone = 'success') {
        return { payload: { id: nanoid(), message, tone } }
      },
    },
    dismissToast(state, action) {
      state.items = state.items.filter((item) => item.id !== action.payload)
    },
  },
})

export const { pushToast, dismissToast } = toastSlice.actions

export const selectToasts = (state) => state.toast.items

export default toastSlice.reducer
