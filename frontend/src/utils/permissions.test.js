import { describe, expect, it } from 'vitest'
import { canEdit } from './permissions'

const author = { id: 2, role: 'USER' }
const admin = { id: 1, role: 'ADMIN' }
const otherUser = { id: 3, role: 'USER' }

describe('canEdit', () => {
  it('разрешает автору редактировать свою запись', () => {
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
