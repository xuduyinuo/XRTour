import assert from 'node:assert/strict'
import { createStatusItems } from '../src/views/admin/dashboardStats.ts'

const items = createStatusItems({
  totals: {
    resources: 15,
    routes: 6,
    categories: 6,
    carousels: 5,
    notices: 5
  },
  enabled: {
    resources: 15,
    routes: 6,
    categories: 6,
    carousels: 5,
    notices: 5
  }
})

assert.deepEqual(items[0], {
  label: '文旅资源',
  enabled: 15,
  total: 15,
  percent: 100
})

console.log('dashboardStats tests passed')
