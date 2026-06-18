<template>
  <section>
    <div class="admin-toolbar">
      <h1 class="admin-title">文旅资源管理</h1>
      <el-input v-model="keyword" placeholder="名称/简介" clearable />
      <el-select v-model="resourceTypeFilter" placeholder="全部类型" clearable>
        <el-option v-for="item in resourceTypes" :key="item.code" :label="item.name" :value="item.code" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="open">新增</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column label="封面" width="110"><template #default="{ row }"><img class="table-cover" :src="row.coverImage" alt="" /></template></el-table-column>
      <el-table-column prop="name" label="名称" min-width="160" />
      <el-table-column label="分类" width="120">
        <template #default="{ row }">{{ categoryName(row.categoryId) }}</template>
      </el-table-column>
      <el-table-column label="类型" width="150">
        <template #default="{ row }">{{ resourceTypeName(row.resourceType) }}</template>
      </el-table-column>
      <el-table-column prop="viewCount" label="浏览量" width="100" />
      <el-table-column label="状态" width="120"><template #default="{ row }"><el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="adminApi.resourceStatus(row.id, row.status)" /></template></el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="open(row)">编辑</el-button>
          <el-popconfirm title="确认逻辑删除该资源？" @confirm="remove(row.id)">
            <template #reference><el-button link type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="page.current" :page-size="page.size" :total="page.total" layout="prev, pager, next" @current-change="load" />
    <el-drawer v-model="visible" size="82%" class="resource-drawer" destroy-on-close :before-close="closeResourceDrawer">
      <template #header>
        <div>
          <h2>{{ form.id ? '编辑文旅资源' : '新增文旅资源' }}</h2>
          <p>按模块填写资源信息，景点类型可批量上传图库图片。</p>
        </div>
      </template>
      <el-form :model="form" label-position="top" class="resource-form">
        <section class="resource-form-section">
          <h3>基础信息</h3>
          <div class="resource-form-grid">
            <el-form-item label="资源名称" class="span-2"><el-input v-model="form.name" placeholder="请输入资源名称" /></el-form-item>
            <el-form-item label="资源类型">
              <el-select v-model="form.resourceType" placeholder="请选择资源类型" filterable>
                <el-option v-for="item in enabledResourceTypes" :key="item.code" :label="item.name" :value="item.code" />
              </el-select>
            </el-form-item>
            <el-form-item label="资源分类">
              <el-select v-model="form.categoryId" placeholder="请选择资源分类" filterable>
                <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="推荐季节"><el-input v-model="form.recommendSeason" placeholder="如：春季、夏季、秋季" /></el-form-item>
            <el-form-item label="适合人群"><el-input v-model="form.suitableCrowd" placeholder="如：家庭游客、研学团队" /></el-form-item>
            <el-form-item label="文化标签" class="span-2"><el-input v-model="form.culturalTags" placeholder="多个标签用逗号分隔" /></el-form-item>
          </div>
        </section>

        <section class="resource-form-section">
          <h3>图文内容</h3>
          <div class="resource-media-layout">
            <el-form-item label="封面图"><ImageUpload v-model="form.coverImage" /></el-form-item>
            <el-form-item v-if="form.resourceType === 'SCENIC_SPOT'" label="景点图库" class="gallery-field">
              <MultiImageUpload v-model="form.imageUrls" />
            </el-form-item>
          </div>
          <el-form-item label="简介"><el-input v-model="form.summary" type="textarea" :rows="3" :maxlength="200" show-word-limit placeholder="用于列表卡片和首页推荐展示，最多200字" /></el-form-item>
          <el-form-item label="详情"><el-input v-model="form.detail" type="textarea" :rows="8" :maxlength="3000" show-word-limit placeholder="填写资源详细介绍、历史文化、游览提示等内容，最多3000字" /></el-form-item>
        </section>

        <section class="resource-form-section">
          <h3>位置与发布</h3>
          <div class="resource-form-grid">
            <el-form-item label="详细地址" class="span-2"><el-input v-model="form.address" placeholder="请输入详细地址，可用于地图搜索" /></el-form-item>
            <el-form-item label="经纬度" class="span-2">
              <div class="coordinate-row">
                <el-input v-model="form.longitude" placeholder="经度" readonly />
                <el-input v-model="form.latitude" placeholder="纬度" readonly />
                <el-button type="primary" @click="openMapPicker">地图选点</el-button>
                <el-button @click="clearCoordinate">清空坐标</el-button>
              </div>
            </el-form-item>
            <el-form-item label="排序值"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
            <el-form-item label="发布状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" /></el-form-item>
          </div>
        </section>
      </el-form>
      <template #footer>
        <el-button @click="closeResourceDrawer()">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-drawer>
    <el-dialog v-model="mapVisible" title="地图选点" width="880px" @opened="initMapPicker">
      <div class="map-search-bar">
        <el-input v-model="mapKeyword" placeholder="搜索辽宁省内地名或景点名称" clearable @keyup.enter="searchMapPlace" />
        <el-button type="primary" :loading="mapSearching" @click="searchMapPlace">搜索定位</el-button>
      </div>
      <div class="map-tip">地图范围限制在辽宁省附近，可搜索地名或直接在地图上点击位置，系统会自动写入经纬度。</div>
      <div ref="mapEl" class="map-picker"></div>
      <template #footer>
        <span class="picked-coordinate">{{ coordinateText }}</span>
        <el-button @click="mapVisible = false">关闭</el-button>
        <el-button type="primary" :disabled="!form.longitude || !form.latitude" @click="mapVisible = false">确认</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import ImageUpload from '@/components/ImageUpload.vue'
import MultiImageUpload from '@/components/MultiImageUpload.vue'
import { adminApi } from '@/api/admin'
import type { Category, ResourceTypeDict, TourResource } from '@/types'

const keyword = ref('')
const resourceTypeFilter = ref('')
const list = ref<TourResource[]>([])
const categories = ref<Category[]>([])
const resourceTypes = ref<ResourceTypeDict[]>([])
const page = reactive({ current: 1, size: 10, total: 0 })
const visible = ref(false)
const saving = ref(false)
const mapVisible = ref(false)
const mapEl = ref<HTMLDivElement>()
const mapKeyword = ref('')
const mapSearching = ref(false)
let map: L.Map | undefined
let marker: L.Marker | undefined
const liaoningBounds = L.latLngBounds([38.7, 118.8], [43.6, 125.9])
const liaoningCenter: L.LatLngExpression = [41.3, 123.4]
const form = reactive<Partial<TourResource>>({ resourceType: 'SCENIC_SPOT', categoryId: 2001, status: 1, sort: 0 })
const enabledResourceTypes = computed(() => resourceTypes.value.filter((item) => item.status === 1))
const coordinateText = computed(() => form.longitude && form.latitude ? `当前坐标：${form.longitude}, ${form.latitude}` : '暂未选择坐标')

async function load() {
  const data = await adminApi.resources({ current: page.current, size: page.size, keyword: keyword.value, resourceType: resourceTypeFilter.value || undefined })
  list.value = data.records
  page.total = data.total
}
async function loadCategories() {
  categories.value = await adminApi.categories()
}
async function loadResourceTypes() {
  resourceTypes.value = await adminApi.resourceTypes()
}
function defaultCategoryId() {
  return categories.value.find((item) => item.status === 1)?.id || categories.value[0]?.id || 2001
}
function defaultResourceType() {
  return enabledResourceTypes.value[0]?.code || resourceTypes.value[0]?.code || 'SCENIC_SPOT'
}
function categoryName(id?: number) {
  return categories.value.find((item) => item.id === id)?.name || id || '-'
}
function resourceTypeName(code?: string) {
  return resourceTypes.value.find((item) => item.code === code)?.name || code || '-'
}
async function open(row?: TourResource) {
  if (!categories.value.length) {
    await loadCategories()
  }
  if (!resourceTypes.value.length) {
    await loadResourceTypes()
  }
  Object.assign(form, row || { id: undefined, name: '', resourceType: defaultResourceType(), categoryId: defaultCategoryId(), coverImage: '', imageUrls: '', summary: '', detail: '', address: '', longitude: '', latitude: '', recommendSeason: '', suitableCrowd: '', culturalTags: '', sort: 0, status: 1 })
  visible.value = true
}
function openMapPicker() {
  mapKeyword.value = form.address || form.name || ''
  mapVisible.value = true
}
function clearCoordinate() {
  form.longitude = ''
  form.latitude = ''
  marker?.remove()
  marker = undefined
}
async function initMapPicker() {
  await nextTick()
  if (!mapEl.value) return
  const lat = Number(form.latitude)
  const lng = Number(form.longitude)
  const hasCoordinate = isValidLiaoningCoordinate(lat, lng)
  const center: L.LatLngExpression = hasCoordinate ? [lat, lng] : liaoningCenter
  if (!map) {
    map = L.map(mapEl.value, {
      maxBounds: liaoningBounds,
      maxBoundsViscosity: 0.9,
      minZoom: 7
    }).setView(center, hasCoordinate ? 13 : 7)
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; OpenStreetMap contributors'
    }).addTo(map)
    map.on('click', (event: L.LeafletMouseEvent) => {
      if (!liaoningBounds.contains(event.latlng)) {
        ElMessage.warning('请选择辽宁省范围内的位置')
        return
      }
      setCoordinate(event.latlng.lat, event.latlng.lng)
    })
  } else {
    map.invalidateSize()
    map.setView(center, hasCoordinate ? 13 : 7)
  }
  map.setMaxBounds(liaoningBounds)
  if (hasCoordinate) {
    setMarker(lat, lng)
  }
  setTimeout(() => map?.invalidateSize(), 80)
}
async function searchMapPlace() {
  const value = mapKeyword.value.trim()
  if (!value) {
    ElMessage.warning('请输入地名或景点名称')
    return
  }
  mapSearching.value = true
  try {
    const params = new URLSearchParams({
      format: 'json',
      limit: '5',
      countrycodes: 'cn',
      addressdetails: '1',
      q: `${value} 辽宁省`
    })
    const response = await fetch(`https://nominatim.openstreetmap.org/search?${params.toString()}`, {
      headers: { Accept: 'application/json' }
    })
    const results = await response.json() as Array<{ lat: string; lon: string; display_name: string }>
    const matched = results.find((item) => isValidLiaoningCoordinate(Number(item.lat), Number(item.lon)))
    if (!matched) {
      ElMessage.warning('未找到辽宁省范围内的匹配地点')
      return
    }
    const lat = Number(matched.lat)
    const lng = Number(matched.lon)
    setCoordinate(lat, lng)
    map?.setView([lat, lng], 14)
    ElMessage.success('已定位到搜索结果')
  } catch {
    ElMessage.error('地点搜索失败，请稍后重试或直接在地图上选点')
  } finally {
    mapSearching.value = false
  }
}
function setCoordinate(lat: number, lng: number) {
  if (!isValidLiaoningCoordinate(lat, lng)) {
    ElMessage.warning('坐标超出辽宁省范围')
    return
  }
  form.latitude = lat.toFixed(6)
  form.longitude = lng.toFixed(6)
  setMarker(lat, lng)
}
function isValidLiaoningCoordinate(lat: number, lng: number) {
  return Number.isFinite(lat) && Number.isFinite(lng) && liaoningBounds.contains([lat, lng])
}
function setMarker(lat: number, lng: number) {
  if (!map) return
  const position: L.LatLngExpression = [lat, lng]
  if (!marker) {
    marker = L.marker(position).addTo(map)
  } else {
    marker.setLatLng(position)
  }
}
async function save() {
  saving.value = true
  try {
    if (form.id) await adminApi.updateResource(form.id, form)
    else await adminApi.createResource(form)
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}
function closeResourceDrawer(done?: () => void) {
  if (!saving.value) {
    releaseFormImages()
  }
  if (done) done()
  else visible.value = false
}
function releaseFormImages() {
  const urls = [
    form.coverImage,
    ...(form.imageUrls || '').split(',')
  ].map((item) => item?.trim()).filter(Boolean) as string[]
  if (urls.length) {
    adminApi.releaseImages(urls).catch(() => undefined)
  }
}
async function remove(id: number) {
  await adminApi.deleteResource(id)
  ElMessage.success('删除成功')
  load()
}
onMounted(async () => {
  await Promise.all([loadCategories(), loadResourceTypes()])
  await load()
})
</script>
