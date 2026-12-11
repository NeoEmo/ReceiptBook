import { Link } from 'react-router-dom'

export default function TabNav({ items, activeKey, label = 'Разделы' }) {
  return (
    <nav aria-label={label} className="tab-nav">
      {items.map((item) => {
        const isActive = item.key === activeKey

        return (
          <Link
            key={item.key}
            to={item.to}
            aria-current={isActive ? 'page' : undefined}
            className={isActive ? 'tab-link tab-link-active' : 'tab-link'}
          >
            {item.label}
          </Link>
        )
      })}
    </nav>
  )
}
