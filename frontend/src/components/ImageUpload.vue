<template>
  <div class="upload-box">
    <el-upload :show-file-list="false" :before-upload="beforeUpload" :http-request="upload">
      <img v-if="modelValue" :src="modelValue" alt="" />
      <el-button v-else>上传图片</el-button>
    </el-upload>
  </div>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/admin'

const props = defineProps<{ modelValue?: string }>()
const emit = defineEmits<{ 'update:modelValue': [value: string] }>()

function beforeUpload(file: File) {
  const okType = ['image/jpeg', 'image/png', 'image/webp'].includes(file.type)
  const okSize = file.size / 1024 / 1024 <= 5
  if (!okType) ElMessage.error('仅支持 jpg、jpeg、png、webp')
  if (!okSize) ElMessage.error('图片不能超过 5MB')
  return okType && okSize
}

async function upload(options: { file: File }) {
  const previous = props.modelValue
  const url = await adminApi.uploadImage(options.file)
  if (previous) {
    adminApi.releaseImages([previous]).catch(() => undefined)
  }
  emit('update:modelValue', url)
  ElMessage.success('上传成功')
}
</script>
