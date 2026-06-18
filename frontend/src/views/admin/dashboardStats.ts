export interface DashboardCounts {
  resources: number
  routes: number
  categories: number
  carousels: number
  notices: number
}

export interface DashboardStatusItem {
  label: string
  enabled: number
  total: number
  percent: number
}

export function createStatusItems(input: { totals: DashboardCounts; enabled: DashboardCounts }): DashboardStatusItem[] {
  const { totals, enabled } = input

  return [
    createStatusItem('文旅资源', enabled.resources, totals.resources),
    createStatusItem('旅游路线', enabled.routes, totals.routes),
    createStatusItem('资源分类', enabled.categories, totals.categories),
    createStatusItem('轮播与通知', enabled.carousels + enabled.notices, totals.carousels + totals.notices)
  ]
}

function createStatusItem(label: string, enabled: number, total: number): DashboardStatusItem {
  return {
    label,
    enabled,
    total,
    percent: total ? Math.round((enabled / total) * 100) : 0
  }
}
