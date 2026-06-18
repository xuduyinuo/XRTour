<template>
  <div class="auth-page">
    <RouterLink to="/" class="auth-home-link">返回首页</RouterLink>
    <section class="auth-shell">
      <div class="auth-brand-panel">
        <img src="/logo.svg" alt="文旅智能推荐平台" class="auth-brand-logo" />
        <p>XRTOUR</p>
        <h1>文旅智能推荐平台</h1>
        <span>整合文旅资源、智能路线推荐与 AI 知识服务，让游客更快找到适合自己的仙人洞镇游览方案。</span>
      </div>

      <el-card class="auth-card">
        <div class="auth-card-head">
          <img src="/logo.svg" alt="文旅智能推荐平台" />
          <div>
            <h2>欢迎登录</h2>
            <p>进入平台，继续探索文旅资源与智能路线。</p>
          </div>
        </div>
        <el-form :model="form" label-position="top" @keyup.enter="submit">
          <el-form-item label="账号"><el-input v-model="form.username" size="large" placeholder="请输入账号" /></el-form-item>
          <el-form-item label="密码"><el-input v-model="form.password" size="large" type="password" show-password placeholder="请输入密码" /></el-form-item>
          <el-button type="primary" class="full auth-submit" size="large" :loading="loading" @click="submit">登录</el-button>
        </el-form>
        <p class="auth-tip">没有账号？<RouterLink to="/register">立即注册</RouterLink></p>
      </el-card>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'

const form = reactive({ username: 'admin', password: 'admin123' })
const loading = ref(false)
const auth = useAuthStore()
const router = useRouter()
const route = useRoute()

async function submit() {
  loading.value = true
  try {
    const data = await auth.login(form.username, form.password)
    const redirect = route.query.redirect as string | undefined
    router.push(redirect || (data.role === 'ADMIN' ? '/admin' : '/'))
  } finally {
    loading.value = false
  }
}
</script>
