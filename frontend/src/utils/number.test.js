import { describe, expect, it } from 'vitest'
import { parseDecimal, parseInteger } from './number'

describe('parseDecimal', () => {
  it('понимает точку и запятую', () => {
    expect(parseDecimal('0.5')).toBe(0.5)
    expect(parseDecimal('0,5')).toBe(0.5)
    expect(parseDecimal('2,25')).toBe(2.25)
  })

  it('игнорирует пробелы, включая неразрывные', () => {
    expect(parseDecimal(' 1 000 ')).toBe(1000)
    expect(parseDecimal('1\u00a0500,5')).toBe(1500.5)
  })

  it('принимает числа', () => {
    expect(parseDecimal(200)).toBe(200)
    expect(parseDecimal(0)).toBe(0)
  })

  it('возвращает null для пустого значения', () => {
    expect(parseDecimal('')).toBeNull()
    expect(parseDecimal('   ')).toBeNull()
    expect(parseDecimal(null)).toBeNull()
    expect(parseDecimal(undefined)).toBeNull()
  })

  it('возвращает NaN для мусора', () => {
    expect(parseDecimal('abc')).toBeNaN()
    expect(parseDecimal('0,5 кг')).toBeNaN()
  })
})

describe('parseInteger', () => {
  it('возвращает целые числа', () => {
    expect(parseInteger('20')).toBe(20)
    expect(parseInteger(' 1 000 ')).toBe(1000)
  })

  it('возвращает NaN для дробей', () => {
    expect(parseInteger('1,5')).toBeNaN()
    expect(parseInteger('0.5')).toBeNaN()
  })

  it('возвращает null для пустого значения', () => {
    expect(parseInteger('')).toBeNull()
    expect(parseInteger(null)).toBeNull()
  })
})
