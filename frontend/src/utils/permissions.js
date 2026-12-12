/**
 * Редактировать запись может её автор или администратор.
 * @param {{authorId?: number}|null|undefined} entity книга или рецепт
 * @param {{id: number, role: string}|null|undefined} user текущий пользователь
 * @returns {boolean}
 */
export function canEdit(entity, user) {
  if (!entity || !user) {
    return false
  }

  if (user.role === 'ADMIN') {
    return true
  }

  return entity.authorId != null && entity.authorId === user.id
}
