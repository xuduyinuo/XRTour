<template>
  <section>
    <h1 class="admin-title">个人信息</h1>
    <el-card class="profile-card">
      <el-descriptions v-if="auth.user" :column="1" border>
        <el-descriptions-item label="账号">{{ auth.user.username }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ auth.user.nickname }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ auth.user.role }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </section>
</template>

<script setup lang="ts">
import { useAuthStore } from '@/store/auth'
const auth = useAuthStore()
</script>
