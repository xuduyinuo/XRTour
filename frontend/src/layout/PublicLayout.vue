<template>
  <div class="public-shell">
    <header class="site-header">
      <div class="topline">
        <RouterLink class="brand-link" to="/">
          <img src="/logo.svg" alt="文旅智能推荐平台" />
          <span>文旅智能推荐平台</span>
        </RouterLink>
        <div class="user-actions">
          <form class="top-search" @submit.prevent="submitSearch">
            <el-input v-model="keyword" :placeholder="searchPlaceholder" clearable />
            <el-button type="primary" native-type="submit">搜索</el-button>
          </form>
          <RouterLink v-if="!auth.token" to="/login">登录</RouterLink>
          <el-dropdown v-else trigger="click" @command="handleUserCommand">
            <button class="avatar-button">
              <el-avatar :size="36" :src="auth.user?.avatar">{{ avatarText }}</el-avatar>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item v-if="auth.isAdmin" command="admin">后台管理</el-dropdown-item>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout">退出</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
      <nav class="blue-nav">
        <div class="blue-nav-inner">
          <RouterLink to="/" class="blue-nav-link" :class="{ active: route.path === '/' }">首页</RouterLink>
          <RouterLink to="/resources" class="blue-nav-link" :class="{ active: route.path.startsWith('/resources') }">文旅资源</RouterLink>
          <RouterLink to="/routes" class="blue-nav-link" :class="{ active: route.path.startsWith('/routes') }">旅游路线</RouterLink>
          <RouterLink to="/recommend" class="blue-nav-link" :class="{ active: route.path === '/recommend' }">智能推荐</RouterLink>
          <RouterLink to="/knowledge" class="blue-nav-link" :class="{ active: route.path === '/knowledge' || route.path.startsWith('/knowledge/') }">知识库</RouterLink>
          <RouterLink to="/knowledge-graph" class="blue-nav-link" :class="{ active: route.path === '/knowledge-graph' }">知识图谱</RouterLink>
          <RouterLink to="/ai" class="blue-nav-link" :class="{ active: route.path === '/ai' }">AI 问答</RouterLink>
        </div>
      </nav>
      <div v-if="showCategoryNav" class="category-nav">
        <div class="category-nav-inner">
          <span class="category-nav-label">资源分类</span>
          <RouterLink to="/resources" class="category-chip" :class="{ active: isAllResourcesActive }">全部资源</RouterLink>
          <RouterLink
            v-for="item in categories"
            :key="item.id"
            :to="`/resources?categoryId=${item.id}`"
            class="category-chip"
            :class="{ active: activeCategoryId === item.id }"
          >
            {{ item.name }}
          </RouterLink>
        </div>
      </div>
    </header>
    <main>
      <RouterView />
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/store/auth'
import { publicCategories } from '@/api/public'
import type { Category } from '@/types'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const keyword = ref('')
const categories = ref<Category[]>([])
const avatarText = computed(() => auth.user?.nickname?.slice(0, 1) || auth.user?.username?.slice(0, 1) || 'U')
const searchPlaceholder = computed(() => '搜索全站内容')
const activeCategoryId = computed(() => {
  const value = typeof route.query.categoryId === 'string' ? Number(route.query.categoryId) : undefined
  return route.path === '/resources' && Number.isFinite(value) ? value : undefined
})
const showCategoryNav = computed(() => route.path.startsWith('/resources'))
const isAllResourcesActive = computed(() => showCategoryNav.value && !activeCategoryId.value)
const fallbackCategories: Category[] = [
  { id: 2001, name: '自然景观', code: 'nature', sort: 10, status: 1 },
  { id: 2002, name: '民族文化', code: 'culture', sort: 20, status: 1 },
  { id: 2003, name: '红色文旅', code: 'red-tourism', sort: 30, status: 1 }
]

onMounted(async () => {
  if (auth.token) {
    auth.fetchCurrent().catch(() => undefined)
  }
  try {
    categories.value = await publicCategories()
  } catch {
    categories.value = fallbackCategories
  }
})

watch(() => route.query.keyword, value => {
  keyword.value = typeof value === 'string' ? value : ''
}, { immediate: true })

function submitSearch() {
  const value = keyword.value.trim()
  if (!value) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  router.push({ path: '/search', query: { keyword: value } })
}

function handleUserCommand(command: string) {
  if (command === 'admin') {
    router.push('/admin')
    return
  }
  if (command === 'profile') {
    router.push('/profile')
    return
  }
  logout()
}

function logout() {
  auth.logout()
  router.push('/login')
}
</script>
