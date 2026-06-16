<template>
  <div class="multi-upload">
    <el-upload
      multiple
      list-type="picture-card"
      :file-list="fileList"
      :before-upload="beforeUpload"
      :http-request="upload"
      :on-remove="remove"
    >
      <el-icon><Plus /></el-icon>
    </el-upload>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import type { UploadFile, UploadRequestOptions } from 'element-plus'
import { adminApi } from '@/api/admin'

const props = defineProps<{ modelValue?: string }>()
const emit = defineEmits<{ 'update:modelValue': [value: string] }>()

const urls = computed(() => (props.modelValue || '').split(',').map((item) => item.trim()).filter(Boolean))
const fileList = computed(() => urls.value.map((url, index) => ({ name: `景点图片${index + 1}`, url })))

function beforeUpload(file: File) {
  const okType = ['image/jpeg', 'image/png', 'image/webp'].includes(file.type)
  const okSize = file.size / 1024 / 1024 <= 5
  if (!okType) ElMessage.error('仅支持 jpg、jpeg、png、webp')
  if (!okSize) ElMessage.error('图片不能超过 5MB')
  return okType && okSize
}

async function upload(options: UploadRequestOptions) {
  const url = await adminApi.uploadImage(options.file)
  emit('update:modelValue', [...urls.value, url].join(','))
  ElMessage.success('图片上传成功')
}

function remove(file: UploadFile) {
  if (file.url) {
    adminApi.releaseImages([file.url]).catch(() => undefined)
  }
  emit('update:modelValue', urls.value.filter((url) => url !== file.url).join(','))
}
</script>
