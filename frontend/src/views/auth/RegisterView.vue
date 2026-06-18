<template>
  <div class="auth-page">
    <RouterLink to="/" class="auth-home-link">返回首页</RouterLink>
    <section class="auth-shell">
      <div class="auth-brand-panel">
        <img src="/logo.svg" alt="文旅智能推荐平台" class="auth-brand-logo" />
        <p>XRTOUR</p>
        <h1>文旅智能推荐平台</h1>
        <span>创建账号后可收藏个人信息、使用智能问答，并获取更贴合兴趣的仙人洞镇旅游路线推荐。</span>
      </div>

      <el-card class="auth-card">
        <div class="auth-card-head">
          <img src="/logo.svg" alt="文旅智能推荐平台" />
          <div>
            <h2>创建账号</h2>
            <p>填写基础信息，开启智能文旅服务。</p>
          </div>
        </div>
        <el-form :model="form" label-position="top" @keyup.enter="submit">
          <el-form-item label="账号"><el-input v-model="form.username" size="large" placeholder="请输入账号" /></el-form-item>
          <el-form-item label="昵称"><el-input v-model="form.nickname" size="large" placeholder="请输入昵称" /></el-form-item>
          <el-form-item label="密码"><el-input v-model="form.password" size="large" type="password" show-password placeholder="请输入密码" /></el-form-item>
          <el-button type="primary" class="full auth-submit" size="large" :loading="loading" @click="submit">注册</el-button>
        </el-form>
        <p class="auth-tip">已有账号？<RouterLink to="/login">返回登录</RouterLink></p>
      </el-card>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { registerApi } from '@/api/auth'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', nickname: '', password: '' })

async function submit() {
  loading.value = true
  try {
    await registerApi(form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>
