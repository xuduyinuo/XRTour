<template>
  <div class="auth-page">
    <el-card class="auth-card">
      <h1>文旅平台登录</h1>
      <el-form :model="form" label-position="top" @keyup.enter="submit">
        <el-form-item label="账号"><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="密码"><el-input v-model="form.password" type="password" show-password /></el-form-item>
        <el-button type="primary" class="full" :loading="loading" @click="submit">登录</el-button>
      </el-form>
      <p class="auth-tip">没有账号？<RouterLink to="/register">立即注册</RouterLink></p>
    </el-card>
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
