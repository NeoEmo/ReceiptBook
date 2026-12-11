import { Link } from 'react-router-dom'
import { tagPath } from '../utils/links'

export default function TagList({ tags = [], tab, empty = '—' }) {
  if (!tags.length) {
    return <span className="text-slate-400 dark:text-slate-500">{empty}</span>
  }

  return (
    <div className="flex max-w-xs flex-wrap gap-1">
      {tags.map((tag) =>
        tab ? (
          <Link key={tag.id} to={tagPath(tag, tab)} className="badge badge-link">
            {tag.title}
          </Link>
        ) : (
          <span key={tag.id} className="badge">
            {tag.title}
          </span>
        ),
      )}
    </div>
  )
}
