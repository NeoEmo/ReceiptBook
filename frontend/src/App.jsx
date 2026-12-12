import { useEffect } from 'react'
import { useDispatch, useSelector } from 'react-redux'
import { Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import ProtectedRoute from './components/ProtectedRoute'
import { selectAuthStatus } from './features/auth/authSlice'
import { bootstrapSession } from './features/auth/thunks'
import BookPage from './pages/BookPage'
import BookFormPage from './pages/BookFormPage'
import BooksPage from './pages/BooksPage'
import LoginPage from './pages/LoginPage'
import NotFoundPage from './pages/NotFoundPage'
import ProfilePage from './pages/ProfilePage'
import RecipeFormPage from './pages/RecipeFormPage'
import RecipePage from './pages/RecipePage'
import RegisterPage from './pages/RegisterPage'
import TagPage from './pages/TagPage'

export default function App() {
  const dispatch = useDispatch()
  const status = useSelector(selectAuthStatus)

  useEffect(() => {
    // сессия живёт в refresh-cookie: пробуем восстановить её один раз при старте
    if (status === 'unknown') {
      dispatch(bootstrapSession())
    }
  }, [dispatch, status])

  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<BooksPage />} />
        <Route path="books/:id" element={<BookPage />} />
        <Route path="recipes/:id" element={<RecipePage />} />
        <Route path="tags/:tagId" element={<TagPage />} />
        <Route path="login" element={<LoginPage />} />
        <Route path="register" element={<RegisterPage />} />
        <Route element={<ProtectedRoute />}>
          <Route path="books/new" element={<BookFormPage />} />
          <Route path="books/:id/edit" element={<BookFormPage />} />
          <Route path="recipes/new" element={<RecipeFormPage />} />
          <Route path="recipes/:id/edit" element={<RecipeFormPage />} />
          <Route path="profile" element={<ProfilePage />} />
        </Route>
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  )
}
