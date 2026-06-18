<template>
  <section>
    <div class="admin-toolbar">
      <h1 class="admin-title">轮播图管理</h1>
      <el-input v-model="keyword" placeholder="标题/副标题" clearable />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="open">新增</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column label="图片" width="150">
        <template #default="{ row }"><img class="carousel-cover" :src="row.imageUrl" alt="" /></template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="160" />
      <el-table-column prop="subtitle" label="副标题" min-width="220" />
      <el-table-column label="跳转类型" width="110">
        <template #default="{ row }">{{ linkTypeName(row.linkType) }}</template>
      </el-table-column>
      <el-table-column label="跳转目标" min-width="160">
        <template #default="{ row }">{{ linkTargetName(row) }}</template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="90" />
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="adminApi.carouselStatus(row.id, row.status)" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="open(row)">编辑</el-button>
          <el-popconfirm title="确认逻辑删除该轮播图？" @confirm="remove(row.id)">
            <template #reference><el-button link type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="page.current" :page-size="page.size" :total="page.total" layout="prev, pager, next" @current-change="load" />

    <el-dialog v-model="visible" title="轮播图" width="720px" :before-close="closeDialog">
      <el-form :model="form" label-width="100px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="副标题"><el-input v-model="form.subtitle" /></el-form-item>
        <el-form-item label="图片"><ImageUpload v-model="form.imageUrl" /></el-form-item>
        <el-form-item label="跳转类型">
          <el-select v-model="form.linkType" @change="handleLinkTypeChange">
            <el-option label="文旅资源" value="RESOURCE" />
            <el-option label="旅游路线" value="ROUTE" />
            <el-option label="外部链接" value="URL" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.linkType === 'RESOURCE'" label="跳转资源">
          <el-select v-model="form.linkId" filterable clearable placeholder="选择要跳转的文旅资源">
            <el-option v-for="item in resources" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-else-if="form.linkType === 'ROUTE'" label="跳转路线">
          <el-select v-model="form.linkId" filterable clearable placeholder="选择要跳转的旅游路线">
            <el-option v-for="item in routes" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-else label="外部链接"><el-input v-model="form.linkUrl" /></el-form-item>
        <el-form-item label="排序/状态">
          <el-input-number v-model="form.sort" />
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" class="ml12" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="closeDialog()">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import { adminApi } from '@/api/admin'
import type { Carousel, TourResource, TourRoute } from '@/types'

const keyword = ref('')
const list = ref<Carousel[]>([])
const resources = ref<TourResource[]>([])
const routes = ref<TourRoute[]>([])
const page = reactive({ current: 1, size: 10, total: 0 })
const visible = ref(false)
const saving = ref(false)
const form = reactive<Partial<Carousel>>({ linkType: 'RESOURCE', status: 1, sort: 0 })

async function load() {
  const data = await adminApi.carousels({ current: page.current, size: page.size, keyword: keyword.value })
  list.value = data.records
  page.total = data.total
}
async function loadTargets() {
  const [resourcePage, routePage] = await Promise.all([
    adminApi.resources({ current: 1, size: 100 }),
    adminApi.routes({ current: 1, size: 100 })
  ])
  resources.value = resourcePage.records
  routes.value = routePage.records
}

async function open(row?: Carousel) {
  if (!resources.value.length || !routes.value.length) {
    await loadTargets()
  }
  Object.assign(form, row || { id: undefined, title: '', subtitle: '', imageUrl: '', linkType: 'RESOURCE', linkId: undefined, linkUrl: '', sort: 0, status: 1 })
  visible.value = true
}
function handleLinkTypeChange() {
  form.linkId = undefined
  form.linkUrl = ''
}
function linkTypeName(type?: string) {
  return type === 'RESOURCE' ? '文旅资源' : type === 'ROUTE' ? '旅游路线' : '外部链接'
}
function linkTargetName(row: Carousel) {
  if (row.linkType === 'URL') return row.linkUrl || '-'
  if (row.linkType === 'ROUTE') return routes.value.find((item) => item.id === row.linkId)?.name || row.linkId || '-'
  return resources.value.find((item) => item.id === row.linkId)?.name || row.linkId || '-'
}

async function save() {
  saving.value = true
  try {
    if (form.id) await adminApi.updateCarousel(form.id, form)
    else await adminApi.createCarousel(form)
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}
function closeDialog(done?: () => void) {
  if (!saving.value && form.imageUrl) {
    adminApi.releaseImages([form.imageUrl]).catch(() => undefined)
  }
  if (done) done()
  else visible.value = false
}

async function remove(id: number) {
  await adminApi.deleteCarousel(id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  await Promise.all([loadTargets(), load()])
})
</script>
