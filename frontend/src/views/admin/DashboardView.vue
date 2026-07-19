<template>
  <section class="dashboard-page">
    <div class="dashboard-hero">
      <div>
        <p>文旅资源管理系统</p>
        <h1>Dashboard</h1>
        <span>当前阶段聚焦基础内容维护、用户管理和前台展示运营。</span>
      </div>
      <div class="dashboard-stage">
        <span>当前阶段</span>
        <strong>基础管理</strong>
      </div>
    </div>

    <div class="dashboard-stat-grid">
      <article v-for="item in statCards" :key="item.label" class="dashboard-stat-card">
        <div class="stat-icon" :class="item.tone">
          <component :is="item.icon" />
        </div>
        <div>
          <p>{{ item.label }}</p>
          <strong>{{ item.value }}</strong>
          <span>{{ item.tip }}</span>
        </div>
      </article>
    </div>

    <div class="dashboard-layout dashboard-main-row">
      <section class="dashboard-panel quick-panel">
        <div class="dashboard-panel-head">
          <div>
            <h2>快捷入口</h2>
            <p>常用后台操作直达</p>
          </div>
        </div>
        <div class="quick-grid">
          <router-link v-for="item in quickActions" :key="item.path" :to="item.path" class="quick-action">
            <component :is="item.icon" />
            <span>{{ item.label }}</span>
          </router-link>
        </div>
      </section>

      <section class="dashboard-panel chart-panel">
        <div class="dashboard-panel-head">
          <div>
            <h2>发布状态</h2>
            <p>启用内容与未启用内容对比</p>
          </div>
        </div>
        <div ref="statusChartRef" class="dashboard-chart"></div>
      </section>
    </div>

    <div class="dashboard-layout dashboard-chart-layout">
      <section class="dashboard-panel chart-panel">
        <div class="dashboard-panel-head">
          <div>
            <h2>系统信息展示</h2>
            <p>后台核心数据结构分布</p>
          </div>
        </div>
        <div ref="systemChartRef" class="dashboard-chart"></div>
      </section>

      <section class="dashboard-panel chart-panel">
        <div class="dashboard-panel-head">
          <div>
            <h2>运营状态展示</h2>
            <p>展示率、内容规模与账号运营概览</p>
          </div>
        </div>
        <div class="operation-panel-body">
          <div class="operation-grid">
            <div v-for="item in operationItems" :key="item.label" class="operation-card">
              <span>{{ item.label }}</span>
              <strong>{{ item.value }}</strong>
              <small>{{ item.tip }}</small>
            </div>
          </div>
          <div ref="operationChartRef" class="dashboard-chart compact"></div>
        </div>
      </section>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import * as echarts from 'echarts/core'
import { BarChart, PieChart, RadarChart } from 'echarts/charts'
import { GridComponent, LegendComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import {
  Bell,
  Share,
  FolderOpened,
  Histogram,
  Picture,
  Place,
  User,
  Van
} from '@element-plus/icons-vue'
import { adminApi } from '@/api/admin'
import { createStatusItems, type DashboardCounts } from './dashboardStats'
import type { Carousel, Category, Notice } from '@/types'

echarts.use([BarChart, PieChart, RadarChart, GridComponent, LegendComponent, TooltipComponent, CanvasRenderer])

const stats = reactive<DashboardCounts>({
  resources: 0,
  routes: 0,
  categories: 0,
  carousels: 0,
  notices: 0
})
const enabledStats = reactive<DashboardCounts>({
  resources: 0,
  routes: 0,
  categories: 0,
  carousels: 0,
  notices: 0
})
const usersTotal = ref(0)
const categories = ref<Category[]>([])
const carousels = ref<Carousel[]>([])
const notices = ref<Notice[]>([])
const statusChartRef = ref<HTMLDivElement>()
const systemChartRef = ref<HTMLDivElement>()
const operationChartRef = ref<HTMLDivElement>()
let statusChart: echarts.ECharts | undefined
let systemChart: echarts.ECharts | undefined
let operationChart: echarts.ECharts | undefined

const statCards = computed(() => [
  { label: '文旅资源', value: stats.resources, tip: `${enabledStats.resources} 个正在前台展示`, icon: Place, tone: 'blue' },
  { label: '旅游路线', value: stats.routes, tip: `${enabledStats.routes} 条已启用路线`, icon: Van, tone: 'green' },
  { label: '用户账号', value: usersTotal.value, tip: '统一账号登录与权限控制', icon: User, tone: 'orange' },
  { label: '运营内容', value: stats.carousels + stats.notices, tip: `${stats.carousels} 张轮播 / ${stats.notices} 条通知`, icon: Histogram, tone: 'purple' }
])

const quickActions = [
  { label: '新增资源', path: '/admin/resources', icon: Place },
  { label: '维护路线', path: '/admin/routes', icon: Van },
  { label: '分类管理', path: '/admin/categories', icon: FolderOpened },
  { label: '轮播图', path: '/admin/carousels', icon: Picture },
  { label: '通知管理', path: '/admin/notices', icon: Bell },
  { label: '知识图谱', path: '/admin/knowledge-graph', icon: Share },
  { label: '用户管理', path: '/admin/users', icon: User }
]

const statusItems = computed(() => createStatusItems({ totals: stats, enabled: enabledStats }))
const averageEnabledPercent = computed(() => {
  const valid = statusItems.value.filter((item) => item.total > 0)
  if (!valid.length) return 0
  return Math.round(valid.reduce((sum, item) => sum + item.percent, 0) / valid.length)
})
const operationItems = computed(() => [
  { label: '前台展示率', value: `${averageEnabledPercent.value}%`, tip: '多模块平均启用率' },
  { label: '内容规模', value: stats.resources + stats.routes + stats.categories, tip: '资源 + 路线 + 分类' },
  { label: '运营素材', value: stats.carousels + stats.notices, tip: '轮播图与通知' },
  { label: '账号数量', value: usersTotal.value, tip: '平台用户总数' }
])

onMounted(async () => {
  window.addEventListener('resize', resizeCharts)
  const [
    resourcePage,
    enabledResourcePage,
    routePage,
    enabledRoutePage,
    userPage,
    categoryList,
    carouselPage,
    enabledCarouselPage,
    noticePage,
    enabledNoticePage
  ] = await Promise.allSettled([
    adminApi.resources({ current: 1, size: 1 }),
    adminApi.resources({ current: 1, size: 1, status: 1 }),
    adminApi.routes({ current: 1, size: 1 }),
    adminApi.routes({ current: 1, size: 1, status: 1 }),
    adminApi.users({ current: 1, size: 1 }),
    adminApi.categories(),
    adminApi.carousels({ current: 1, size: 1 }),
    adminApi.carousels({ current: 1, size: 1, status: 1 }),
    adminApi.notices({ current: 1, size: 1 }),
    adminApi.notices({ current: 1, size: 1, status: 1 })
  ])

  if (resourcePage.status === 'fulfilled') {
    stats.resources = resourcePage.value.total
  }
  if (enabledResourcePage.status === 'fulfilled') {
    enabledStats.resources = enabledResourcePage.value.total
  }
  if (routePage.status === 'fulfilled') {
    stats.routes = routePage.value.total
  }
  if (enabledRoutePage.status === 'fulfilled') {
    enabledStats.routes = enabledRoutePage.value.total
  }
  if (userPage.status === 'fulfilled') {
    usersTotal.value = userPage.value.total
  }
  if (categoryList.status === 'fulfilled') {
    categories.value = categoryList.value
    stats.categories = categoryList.value.length
    enabledStats.categories = categoryList.value.filter((item) => item.status === 1).length
  }
  if (carouselPage.status === 'fulfilled') {
    carousels.value = carouselPage.value.records
    stats.carousels = carouselPage.value.total
  }
  if (enabledCarouselPage.status === 'fulfilled') {
    enabledStats.carousels = enabledCarouselPage.value.total
  }
  if (noticePage.status === 'fulfilled') {
    notices.value = noticePage.value.records
    stats.notices = noticePage.value.total
  }
  if (enabledNoticePage.status === 'fulfilled') {
    enabledStats.notices = enabledNoticePage.value.total
  }
  await nextTick()
  renderCharts()
})

watch([statusItems, operationItems], () => {
  nextTick(renderCharts)
}, { deep: true })

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  statusChart?.dispose()
  systemChart?.dispose()
  operationChart?.dispose()
})

function renderCharts() {
  renderStatusChart()
  renderSystemChart()
  renderOperationChart()
}

function renderStatusChart() {
  if (!statusChartRef.value) return
  statusChart ||= echarts.init(statusChartRef.value)
  statusChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { bottom: 0 },
    grid: { left: 16, right: 16, top: 24, bottom: 48, containLabel: true },
    xAxis: { type: 'category', data: statusItems.value.map((item) => item.label), axisTick: { show: false } },
    yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#edf2f7' } } },
    series: [
      { name: '启用', type: 'bar', data: statusItems.value.map((item) => item.enabled), itemStyle: { color: '#2f80ed', borderRadius: [6, 6, 0, 0] } },
      { name: '未启用', type: 'bar', data: statusItems.value.map((item) => Math.max(item.total - item.enabled, 0)), itemStyle: { color: '#d9e7ff', borderRadius: [6, 6, 0, 0] } }
    ]
  })
}

function renderSystemChart() {
  if (!systemChartRef.value) return
  systemChart ||= echarts.init(systemChartRef.value)
  systemChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', right: 8, top: 'center' },
    color: ['#2f80ed', '#27ae60', '#f2994a', '#9b51e0', '#00a8c8'],
    series: [
      {
        name: '系统数据',
        type: 'pie',
        radius: ['48%', '70%'],
        center: ['38%', '50%'],
        label: { formatter: '{b}\n{c}' },
        data: [
          { name: '文旅资源', value: stats.resources },
          { name: '旅游路线', value: stats.routes },
          { name: '资源分类', value: stats.categories },
          { name: '用户账号', value: usersTotal.value },
          { name: '运营内容', value: stats.carousels + stats.notices }
        ]
      }
    ]
  })
}

function renderOperationChart() {
  if (!operationChartRef.value) return
  operationChart ||= echarts.init(operationChartRef.value)
  operationChart.setOption({
    tooltip: {},
    radar: {
      radius: '70%',
      indicator: [
        { name: '资源', max: Math.max(stats.resources, 1) },
        { name: '路线', max: Math.max(stats.routes, 1) },
        { name: '分类', max: Math.max(stats.categories, 1) },
        { name: '轮播', max: Math.max(stats.carousels, 1) },
        { name: '通知', max: Math.max(stats.notices, 1) }
      ],
      splitArea: { areaStyle: { color: ['#f8fbff', '#eef6ff'] } }
    },
    series: [
      {
        name: '启用数量',
        type: 'radar',
        data: [
          {
            value: [enabledStats.resources, enabledStats.routes, enabledStats.categories, enabledStats.carousels, enabledStats.notices],
            name: '启用数量',
            areaStyle: { color: 'rgba(47, 128, 237, .24)' },
            lineStyle: { color: '#2f80ed' },
            itemStyle: { color: '#2f80ed' }
          }
        ]
      }
    ]
  })
}

function resizeCharts() {
  statusChart?.resize()
  systemChart?.resize()
  operationChart?.resize()
}
</script>
