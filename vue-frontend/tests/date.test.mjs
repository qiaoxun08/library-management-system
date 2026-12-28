import test from 'node:test'
import assert from 'node:assert/strict'
import { formatDate, formatDateTime } from '../src/utils/date.js'

test('formatDate handles empty and invalid values', () => {
  assert.equal(formatDate(null), '-')
  assert.equal(formatDate('not-a-date'), '未知')
})

test('formatDate accepts structured date arrays', () => {
  const output = formatDate([2026, 12, 28, 20, 30, 0])
  assert.match(output, /2026/)
  assert.notEqual(output, '未知')
})

test('formatDateTime preserves seconds', () => {
  const output = formatDateTime([2026, 12, 28, 20, 30, 15])
  assert.match(output, /2026/)
  assert.match(output, /15/)
})
