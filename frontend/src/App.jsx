import { Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import BookPage from './pages/BookPage'
import BooksPage from './pages/BooksPage'
import NotFoundPage from './pages/NotFoundPage'
import RecipePage from './pages/RecipePage'
import TagPage from './pages/TagPage'

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<BooksPage />} />
        <Route path="books/:id" element={<BookPage />} />
        <Route path="recipes/:id" element={<RecipePage />} />
        <Route path="tags/:tagId" element={<TagPage />} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  )
}
