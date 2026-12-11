import { Link } from 'react-router-dom'
import { formatDateTime, formatMinutes } from '../utils/format'
import { difficultyLabels, labelOf } from '../utils/labels'

export default function RecipesTable({ recipes = [] }) {
  return (
    <table className="table">
      <thead>
        <tr>
          <th>Название</th>
          <th>Категория</th>
          <th>Сложность</th>
          <th>Время</th>
          <th>Обновлён</th>
        </tr>
      </thead>
      <tbody>
        {recipes.map((recipe) => (
          <tr key={recipe.id}>
            <td className="min-w-48">
              <Link to={`/recipes/${recipe.id}`} className="font-medium">
                {recipe.title}
              </Link>
            </td>
            <td>{recipe.category?.name || 'Не указано'}</td>
            <td>{labelOf(difficultyLabels, recipe.difficulty)}</td>
            <td className="whitespace-nowrap">{formatMinutes(recipe.time)}</td>
            <td className="whitespace-nowrap text-slate-600 dark:text-slate-400">{formatDateTime(recipe.updatedAt)}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
