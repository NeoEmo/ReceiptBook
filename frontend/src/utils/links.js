export function tagPath(tag, tab = 'books') {
  const params = new URLSearchParams()

  if (tag?.title) {
    params.set('title', tag.title)
  }

  if (tab) {
    params.set('tab', tab)
  }

  const query = params.toString()

  return `/tags/${tag.id}${query ? `?${query}` : ''}`
}
