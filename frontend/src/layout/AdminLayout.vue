<template>
  <el-container class="admin-shell">
    <el-aside width="220px" class="admin-aside">
      <div class="admin-logo">XRTour 管理</div>
      <el-menu router :default-active="activeMenu" background-color="#14345b" text-color="#d7e7ff" active-text-color="#ffffff">
        <el-menu-item index="/admin"><el-icon><DataBoard /></el-icon>Dashboard</el-menu-item>
        <el-menu-item index="/admin/users"><el-icon><User /></el-icon>用户管理</el-menu-item>
        <el-menu-item index="/admin/categories"><el-icon><CollectionTag /></el-icon>分类管理</el-menu-item>
        <el-menu-item index="/admin/resource-types"><el-icon><Tickets /></el-icon>类型管理</el-menu-item>
        <el-menu-item index="/admin/carousels"><el-icon><Picture /></el-icon>轮播图管理</el-menu-item>
        <el-menu-item index="/admin/notices"><el-icon><Bell /></el-icon>通知管理</el-menu-item>
        <el-menu-item index="/admin/resources"><el-icon><Location /></el-icon>文旅资源</el-menu-item>
        <el-menu-item index="/admin/routes"><el-icon><Guide /></el-icon>旅游路线</el-menu-item>
        <el-menu-item index="/admin/knowledge"><el-icon><Reading /></el-icon>知识库管理</el-menu-item>
        <el-menu-item index="/admin/knowledge-relations"><el-icon><Share /></el-icon>知识关系管理</el-menu-item>
        <el-menu-item index="/admin/knowledge-graph"><el-icon><Share /></el-icon>知识图谱管理</el-menu-item>
        <el-menu-item index="/admin/ai-chat-logs"><el-icon><ChatDotRound /></el-icon>AI 问答日志</el-menu-item>
        <el-menu-item index="/admin/profile"><el-icon><Setting /></el-icon>个人信息</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="admin-header">
        <span>文旅资源管理系统</span>
        <div>
          <el-button text @click="$router.push('/')">用户端</el-button>
          <el-button text @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main class="admin-main">
        <RouterView />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { Bell, ChatDotRound, CollectionTag, DataBoard, Guide, Location, Picture, Reading, Setting, Share, Tickets, User } from '@element-plus/icons-vue'
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()
const activeMenu = computed(() => {
  if (route.path === '/admin') return '/admin'
  if (route.path.startsWith('/admin/knowledge-graph')) return '/admin/knowledge-graph'
  if (route.path.startsWith('/admin/knowledge-relations')) return '/admin/knowledge-relations'
  if (route.path.startsWith('/admin/ai-chat-logs')) return '/admin/ai-chat-logs'
  if (route.path.startsWith('/admin/resource-types')) return '/admin/resource-types'
  const matched = [
    '/admin/users',
    '/admin/categories',
    '/admin/carousels',
    '/admin/notices',
    '/admin/resources',
    '/admin/routes',
    '/admin/knowledge',
    '/admin/profile'
  ].find((path) => route.path.startsWith(path))
  return matched || '/admin'
})
function logout() {
  auth.logout()
  router.push('/login')
}
</script>
