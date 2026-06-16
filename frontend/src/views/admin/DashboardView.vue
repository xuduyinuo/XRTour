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

    <div class="dashboard-layout">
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

      <section class="dashboard-panel status-panel">
        <div class="dashboard-panel-head">
          <div>
            <h2>发布状态</h2>
            <p>启用内容占比</p>
          </div>
        </div>
        <div class="status-list">
          <div v-for="item in statusItems" :key="item.label" class="status-row">
            <div>
              <strong>{{ item.label }}</strong>
              <span>{{ item.enabled }} 启用 / {{ item.total }} 总数</span>
            </div>
            <el-progress :percentage="item.percent" :stroke-width="10" :show-text="false" />
          </div>
        </div>
      </section>
    </div>

    <div class="dashboard-layout lower">
      <section class="dashboard-panel">
        <div class="dashboard-panel-head">
          <div>
            <h2>最新文旅资源</h2>
            <p>最近维护的资源内容</p>
          </div>
          <router-link to="/admin/resources">查看全部</router-link>
        </div>
        <div class="dashboard-list">
          <router-link v-for="item in recentResources" :key="item.id" :to="`/resources/${item.id}`" class="dashboard-list-item">
            <img :src="item.coverImage" alt="" />
            <div>
              <strong>{{ item.name }}</strong>
              <span>{{ resourceTypeName(item.resourceType) }} · {{ item.status === 1 ? '已启用' : '已禁用' }}</span>
              <p>{{ item.summary || '暂无简介' }}</p>
            </div>
          </router-link>
          <el-empty v-if="!recentResources.length" description="暂无资源" />
        </div>
      </section>

      <section class="dashboard-panel">
        <div class="dashboard-panel-head">
          <div>
            <h2>最新旅游路线</h2>
            <p>线路内容概览</p>
          </div>
          <router-link to="/admin/routes">查看全部</router-link>
        </div>
        <div class="dashboard-list compact">
          <router-link v-for="item in recentRoutes" :key="item.id" :to="`/routes/${item.id}`" class="dashboard-list-item">
            <img :src="item.coverImage" alt="" />
            <div>
              <strong>{{ item.name }}</strong>
              <span>{{ item.theme || '未设置主题' }} · {{ item.status === 1 ? '已启用' : '已禁用' }}</span>
              <p>{{ item.summary || '暂无简介' }}</p>
            </div>
          </router-link>
          <el-empty v-if="!recentRoutes.length" description="暂无路线" />
        </div>
      </section>
    </div>

    <section class="dashboard-panel roadmap-panel">
      <div class="dashboard-panel-head">
        <div>
          <h2>建设进度</h2>
          <p>第一阶段功能完成情况</p>
        </div>
      </div>
      <div class="roadmap-grid">
        <div v-for="item in roadmap" :key="item.title" class="roadmap-item">
          <el-tag :type="item.type">{{ item.state }}</el-tag>
          <strong>{{ item.title }}</strong>
          <span>{{ item.desc }}</span>
        </div>
      </div>
    </section>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import {
  Bell,
  Collection,
  Flag,
  FolderOpened,
  Histogram,
  Picture,
  Place,
  User,
  Van
} from '@element-plus/icons-vue'
import { adminApi } from '@/api/admin'
import type { Carousel, Category, Notice, ResourceTypeDict, TourResource, TourRoute } from '@/types'

const stats = reactive({
  resources: 0,
  routes: 0,
  users: 0,
  categories: 0,
  carousels: 0,
  notices: 0
})
const resources = ref<TourResource[]>([])
const routes = ref<TourRoute[]>([])
const categories = ref<Category[]>([])
const resourceTypes = ref<ResourceTypeDict[]>([])
const carousels = ref<Carousel[]>([])
const notices = ref<Notice[]>([])

const statCards = computed(() => [
  { label: '文旅资源', value: stats.resources, tip: `${enabledResources.value} 个正在前台展示`, icon: Place, tone: 'blue' },
  { label: '旅游路线', value: stats.routes, tip: `${enabledRoutes.value} 条已启用路线`, icon: Van, tone: 'green' },
  { label: '用户账号', value: stats.users, tip: '统一账号登录与权限控制', icon: User, tone: 'orange' },
  { label: '运营内容', value: stats.carousels + stats.notices, tip: `${stats.carousels} 张轮播 / ${stats.notices} 条通知`, icon: Histogram, tone: 'purple' }
])

const quickActions = [
  { label: '新增资源', path: '/admin/resources', icon: Place },
  { label: '维护路线', path: '/admin/routes', icon: Van },
  { label: '分类管理', path: '/admin/categories', icon: FolderOpened },
  { label: '轮播图', path: '/admin/carousels', icon: Picture },
  { label: '通知管理', path: '/admin/notices', icon: Bell },
  { label: '用户管理', path: '/admin/users', icon: User }
]

const enabledResources = computed(() => resources.value.filter((item) => item.status === 1).length)
const enabledRoutes = computed(() => routes.value.filter((item) => item.status === 1).length)
const enabledCategories = computed(() => categories.value.filter((item) => item.status === 1).length)
const enabledCarousels = computed(() => carousels.value.filter((item) => item.status === 1).length)
const enabledNotices = computed(() => notices.value.filter((item) => item.status === 1).length)
const recentResources = computed(() => resources.value.slice(0, 4))
const recentRoutes = computed(() => routes.value.slice(0, 4))

const statusItems = computed(() => [
  { label: '文旅资源', enabled: enabledResources.value, total: stats.resources, percent: percent(enabledResources.value, stats.resources) },
  { label: '旅游路线', enabled: enabledRoutes.value, total: stats.routes, percent: percent(enabledRoutes.value, stats.routes) },
  { label: '资源分类', enabled: enabledCategories.value, total: stats.categories, percent: percent(enabledCategories.value, stats.categories) },
  { label: '轮播与通知', enabled: enabledCarousels.value + enabledNotices.value, total: stats.carousels + stats.notices, percent: percent(enabledCarousels.value + enabledNotices.value, stats.carousels + stats.notices) }
])

const roadmap = [
  { title: '基础内容管理', desc: '资源、分类、类型、路线、轮播与通知已接入后台维护。', state: '进行中', type: 'primary' as const },
  { title: '用户与权限', desc: '普通用户和管理员使用统一登录入口，后台接口按角色控制。', state: '已接入', type: 'success' as const },
  { title: '云端图片存储', desc: '图片上传至腾讯云 COS，临时文件保存后转正。', state: '已接入', type: 'success' as const },
  { title: '智能推荐模块', desc: '当前阶段预留扩展位置，后续可接入 AI 推荐和问答。', state: '预留', type: 'warning' as const }
]

function percent(enabled: number, total: number) {
  return total ? Math.round((enabled / total) * 100) : 0
}

function resourceTypeName(code?: string) {
  return resourceTypes.value.find((item) => item.code === code)?.name || code || '资源'
}

onMounted(async () => {
  const [resourcePage, routePage, userPage, categoryList, typeList, carouselPage, noticePage] = await Promise.allSettled([
    adminApi.resources({ current: 1, size: 6 }),
    adminApi.routes({ current: 1, size: 6 }),
    adminApi.users({ current: 1, size: 1 }),
    adminApi.categories(),
    adminApi.resourceTypes(),
    adminApi.carousels({ current: 1, size: 20 }),
    adminApi.notices({ current: 1, size: 20 })
  ])

  if (resourcePage.status === 'fulfilled') {
    resources.value = resourcePage.value.records
    stats.resources = resourcePage.value.total
  }
  if (routePage.status === 'fulfilled') {
    routes.value = routePage.value.records
    stats.routes = routePage.value.total
  }
  if (userPage.status === 'fulfilled') {
    stats.users = userPage.value.total
  }
  if (categoryList.status === 'fulfilled') {
    categories.value = categoryList.value
    stats.categories = categoryList.value.length
  }
  if (typeList.status === 'fulfilled') {
    resourceTypes.value = typeList.value
  }
  if (carouselPage.status === 'fulfilled') {
    carousels.value = carouselPage.value.records
    stats.carousels = carouselPage.value.total
  }
  if (noticePage.status === 'fulfilled') {
    notices.value = noticePage.value.records
    stats.notices = noticePage.value.total
  }
})
</script>
