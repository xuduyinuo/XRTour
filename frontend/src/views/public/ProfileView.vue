<template>
  <section class="page-wrap narrow">
    <h1>个人中心</h1>
    <el-card class="profile-card" v-if="auth.user">
      <el-form :model="form" label-width="90px">
        <el-form-item label="头像">
          <el-upload :show-file-list="false" :before-upload="beforeUpload" :http-request="uploadAvatar">
            <el-avatar :size="96" :src="form.avatar">{{ avatarText }}</el-avatar>
          </el-upload>
        </el-form-item>
        <el-form-item label="用户名"><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item label="角色"><el-input :model-value="auth.user.role" disabled /></el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="save">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/store/auth'
import { releaseAvatarUploadApi, uploadAvatarApi } from '@/api/auth'

const auth = useAuthStore()
const saving = ref(false)
const form = reactive({ username: '', nickname: '', avatar: '' })
const avatarText = computed(() => form.nickname?.slice(0, 1) || form.username?.slice(0, 1) || 'U')

onMounted(async () => {
  if (!auth.user && auth.token) {
    await auth.fetchCurrent()
  }
  if (auth.user) {
    form.username = auth.user.username
    form.nickname = auth.user.nickname
    form.avatar = auth.user.avatar || ''
  }
})

function beforeUpload(file: File) {
  const okType = ['image/jpeg', 'image/png', 'image/webp'].includes(file.type)
  const okSize = file.size / 1024 / 1024 <= 5
  if (!okType) ElMessage.error('仅支持 jpg、jpeg、png、webp')
  if (!okSize) ElMessage.error('图片不能超过 5MB')
  return okType && okSize
}

async function uploadAvatar(options: { file: File }) {
  const url = await uploadAvatarApi(options.file)
  form.avatar = url
  try {
    await auth.updateProfile({ username: form.username.trim(), nickname: form.nickname.trim(), avatar: form.avatar })
  } catch (error) {
    await releaseAvatarUploadApi([url]).catch(() => undefined)
    throw error
  }
  ElMessage.success('头像上传成功')
}

async function save() {
  if (!form.username.trim()) {
    ElMessage.warning('请输入用户名')
    return
  }
  saving.value = true
  try {
    await auth.updateProfile({ username: form.username.trim(), nickname: form.nickname.trim(), avatar: form.avatar })
    ElMessage.success('保存成功')
  } finally {
    saving.value = false
  }
}
</script>
