import { describe, expect, it } from 'vitest'
import { canDelete, canEdit, canManageCollaborators } from './permissions'

const author = { id: 2, role: 'USER' }
const admin = { id: 1, role: 'ADMIN' }
const otherUser = { id: 3, role: 'USER' }

describe('canEdit', () => {
  it('доверяет флагу canEdit с сервера', () => {
    expect(canEdit({ canEdit: true, authorId: 99 }, otherUser)).toBe(true)
    expect(canEdit({ canEdit: false, authorId: 3 }, otherUser)).toBe(false)
  })

  it('разрешает автору редактировать свою запись без флага', () => {
    expect(canEdit({ authorId: 2 }, author)).toBe(true)
  })

  it('запрещает редактировать чужую запись', () => {
    expect(canEdit({ authorId: 2 }, otherUser)).toBe(false)
  })

  it('разрешает администратору редактировать любую запись', () => {
    expect(canEdit({ authorId: 2 }, admin)).toBe(true)
  })

  it('запрещает гостю', () => {
    expect(canEdit({ authorId: 2 }, null)).toBe(false)
  })

  it('запрещает без записи', () => {
    expect(canEdit(null, admin)).toBe(false)
  })
})

describe('canDelete', () => {
  it('доверяет флагу canDelete с сервера', () => {
    expect(canDelete({ canDelete: false, canEdit: true }, author)).toBe(false)
    expect(canDelete({ canDelete: true, canEdit: false }, otherUser)).toBe(true)
  })

  it('без флага повторяет canEdit', () => {
    expect(canDelete({ authorId: 2 }, author)).toBe(true)
    expect(canDelete({ authorId: 2 }, otherUser)).toBe(false)
  })
})

describe('canManageCollaborators', () => {
  it('читает флаг из DTO', () => {
    expect(canManageCollaborators({ canManageCollaborators: true })).toBe(true)
    expect(canManageCollaborators({ canManageCollaborators: false })).toBe(false)
    expect(canManageCollaborators(null)).toBe(false)
  })
})
