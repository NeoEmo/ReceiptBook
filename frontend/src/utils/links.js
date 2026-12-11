export function tagPath(tag, tab = 'books') {
  const params = new URLSearchParams()

  if (tab && tab !== 'books') {
    params.set('tab', tab)
  }

  const query = params.toString()

  return `/tags/${tag.id}${query ? `?${query}` : ''}`
}
