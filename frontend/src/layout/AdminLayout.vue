<template>
  <el-container class="admin-shell">
    <el-aside width="220px" class="admin-aside">
      <div class="admin-logo">XRTour 管理</div>
      <el-menu router :default-active="$route.path" background-color="#14345b" text-color="#d7e7ff" active-text-color="#ffffff">
        <el-menu-item index="/admin"><el-icon><DataBoard /></el-icon>Dashboard</el-menu-item>
        <el-menu-item index="/admin/users"><el-icon><User /></el-icon>用户管理</el-menu-item>
        <el-menu-item index="/admin/categories"><el-icon><CollectionTag /></el-icon>分类管理</el-menu-item>
        <el-menu-item index="/admin/resource-types"><el-icon><Tickets /></el-icon>类型管理</el-menu-item>
        <el-menu-item index="/admin/carousels"><el-icon><Picture /></el-icon>轮播图管理</el-menu-item>
        <el-menu-item index="/admin/notices"><el-icon><Bell /></el-icon>通知管理</el-menu-item>
        <el-menu-item index="/admin/resources"><el-icon><Location /></el-icon>文旅资源</el-menu-item>
        <el-menu-item index="/admin/routes"><el-icon><Guide /></el-icon>旅游路线</el-menu-item>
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
import { Bell, CollectionTag, DataBoard, Guide, Location, Picture, Setting, Tickets, User } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'

const router = useRouter()
const auth = useAuthStore()
function logout() {
  auth.logout()
  router.push('/login')
}
</script>
