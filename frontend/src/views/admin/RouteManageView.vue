<template>
  <section>
    <div class="admin-toolbar">
      <h1 class="admin-title">旅游路线管理</h1>
      <el-input v-model="keyword" placeholder="路线名称" clearable />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="open">新增</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column label="封面" width="110"><template #default="{ row }"><img class="table-cover" :src="row.coverImage" alt="" /></template></el-table-column>
      <el-table-column prop="name" label="名称" min-width="160" />
      <el-table-column prop="theme" label="主题" width="130" />
      <el-table-column prop="duration" label="时长" width="120" />
      <el-table-column label="状态" width="120"><template #default="{ row }"><el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="adminApi.routeStatus(row.id, row.status)" /></template></el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="open(row)">编辑</el-button>
          <el-popconfirm title="确认逻辑删除该路线？" @confirm="remove(row.id)">
            <template #reference><el-button link type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="page.current" :page-size="page.size" :total="page.total" layout="prev, pager, next" @current-change="load" />
    <el-drawer v-model="visible" size="82%" class="resource-drawer" destroy-on-close :before-close="closeRouteDrawer">
      <template #header>
        <div>
          <h2>{{ form.id ? '编辑旅游路线' : '新增旅游路线' }}</h2>
          <p>按模块填写路线信息，并绑定路线包含的文旅资源。</p>
        </div>
      </template>
      <el-form :model="form" label-position="top" class="resource-form">
        <section class="resource-form-section">
          <h3>基础信息</h3>
          <div class="resource-form-grid">
            <el-form-item label="路线名称" class="span-2"><el-input v-model="form.name" placeholder="请输入路线名称" /></el-form-item>
            <el-form-item label="路线主题"><el-input v-model="form.theme" placeholder="如：生态研学、民族文化、红色文旅" /></el-form-item>
            <el-form-item label="建议时长"><el-input v-model="form.duration" placeholder="如：1天、2天1晚" /></el-form-item>
            <el-form-item label="适合人群"><el-input v-model="form.suitableCrowd" placeholder="如：家庭游客、研学团队" /></el-form-item>
            <el-form-item label="推荐季节"><el-input v-model="form.recommendSeason" placeholder="如：春季、夏季、秋季" /></el-form-item>
          </div>
        </section>

        <section class="resource-form-section">
          <h3>图文内容</h3>
          <div class="resource-media-layout">
            <el-form-item label="封面图"><ImageUpload v-model="form.coverImage" /></el-form-item>
            <el-form-item label="简介"><el-input v-model="form.summary" type="textarea" :rows="4" :maxlength="200" show-word-limit placeholder="用于列表卡片和首页推荐展示，最多200字" /></el-form-item>
          </div>
          <el-form-item label="路线详情"><el-input v-model="form.detail" type="textarea" :rows="8" :maxlength="3000" show-word-limit placeholder="填写行程安排、途经亮点、游览建议等内容，最多3000字" /></el-form-item>
        </section>

        <section class="resource-form-section">
          <h3>路线资源</h3>
          <el-form-item label="绑定资源">
            <el-select v-model="form.resourceIds" multiple filterable placeholder="选择路线包含的文旅资源" class="full-select">
              <el-option v-for="r in resources" :key="r.id" :label="`${r.name}（${resourceTypeName(r.resourceType)}）`" :value="r.id" />
            </el-select>
          </el-form-item>
        </section>

        <section class="resource-form-section">
          <h3>发布设置</h3>
          <div class="resource-form-grid">
            <el-form-item label="排序值"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
            <el-form-item label="发布状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" /></el-form-item>
          </div>
        </section>
      </el-form>
      <template #footer>
        <el-button @click="closeRouteDrawer()">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-drawer>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import { adminApi } from '@/api/admin'
import type { TourResource, TourRoute } from '@/types'

const keyword = ref('')
const list = ref<TourRoute[]>([])
const resources = ref<TourResource[]>([])
const page = reactive({ current: 1, size: 10, total: 0 })
const visible = ref(false)
const saving = ref(false)
const form = reactive<Partial<TourRoute>>({ status: 1, sort: 0, resourceIds: [] })

async function load() {
  const data = await adminApi.routes({ current: page.current, size: page.size, keyword: keyword.value })
  list.value = data.records
  page.total = data.total
}
function resourceTypeName(code?: string) {
  return code === 'SCENIC_SPOT' ? '景点' : code === 'CULTURAL_STORY' ? '民族故事' : code || '资源'
}
async function open(row?: TourRoute) {
  if (!resources.value.length) resources.value = (await adminApi.resources({ current: 1, size: 100 })).records
  Object.assign(form, row || { id: undefined, name: '', theme: '', coverImage: '', summary: '', detail: '', duration: '', suitableCrowd: '', recommendSeason: '', sort: 0, status: 1, resourceIds: [] })
  if (row?.id) form.resourceIds = (await adminApi.routeResources(row.id)).map((item) => item.id)
  visible.value = true
}
async function save() {
  saving.value = true
  try {
    if (form.id) await adminApi.updateRoute(form.id, form)
    else await adminApi.createRoute(form)
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}
function closeRouteDrawer(done?: () => void) {
  if (!saving.value && form.coverImage) {
    adminApi.releaseImages([form.coverImage]).catch(() => undefined)
  }
  if (done) done()
  else visible.value = false
}
async function remove(id: number) {
  await adminApi.deleteRoute(id)
  ElMessage.success('删除成功')
  load()
}
onMounted(load)
</script>
