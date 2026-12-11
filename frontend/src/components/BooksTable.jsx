import { Link } from 'react-router-dom'
import { formatDateTime } from '../utils/format'
import { labelOf, visibilityLabels } from '../utils/labels'
import TagList from './TagList'

export default function BooksTable({ books = [] }) {
  return (
    <table className="table">
      <thead>
        <tr>
          <th>Книга</th>
          <th>Описание</th>
          <th>Рецептов</th>
          <th>Автор</th>
          <th>Видимость</th>
          <th>Теги</th>
          <th>Создана</th>
        </tr>
      </thead>
      <tbody>
        {books.map((book) => (
          <tr key={book.id}>
            <td className="min-w-48">
              <Link to={`/books/${book.id}`} className="font-medium">
                {book.title}
              </Link>
            </td>
            <td className="max-w-xs text-slate-600 dark:text-slate-400">
              <span className="line-clamp-2">{book.description || '—'}</span>
            </td>
            <td>{book.recipeCount}</td>
            <td>{book.authorName || '—'}</td>
            <td>
              <span className="badge">{labelOf(visibilityLabels, book.visibility)}</span>
            </td>
            <td>
              <TagList tags={book.tags} tab="books" />
            </td>
            <td className="whitespace-nowrap text-slate-600 dark:text-slate-400">{formatDateTime(book.createdAt)}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
