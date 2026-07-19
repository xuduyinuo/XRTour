<template>
  <section class="detail-wrap" v-if="detail">
    <img class="detail-cover" :src="detail.coverImage" alt="" />
    <div class="detail-content">
      <h1>{{ detail.name }}</h1>
      <div class="meta">
        <el-tag>{{ detail.resourceType === 'SCENIC_SPOT' ? '景点' : '民族故事' }}</el-tag>
        <span>{{ detail.address }}</span>
        <span>浏览 {{ detail.viewCount }}</span>
      </div>
      <p class="lead">{{ detail.summary }}</p>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="推荐季节">{{ detail.recommendSeason }}</el-descriptions-item>
        <el-descriptions-item label="适合人群">{{ detail.suitableCrowd }}</el-descriptions-item>
        <el-descriptions-item label="文化标签">{{ detail.culturalTags }}</el-descriptions-item>
        <el-descriptions-item label="经纬度">{{ detail.longitude }} / {{ detail.latitude }}</el-descriptions-item>
      </el-descriptions>
      <MapGuideCard title="资源地图导览" :points="guidePoints" />
      <article class="rich-text">{{ detail.detail }}</article>
      <section v-if="galleryImages.length" class="resource-gallery">
        <h2>景点图库</h2>
        <div>
          <img
            v-for="(url, index) in galleryImages"
            :key="url"
            class="gallery-thumb"
            :src="url"
            alt=""
            @click="openPreview(index)"
          />
        </div>
      </section>
      <el-image-viewer
        v-if="previewVisible"
        :url-list="galleryImages"
        :initial-index="previewIndex"
        teleported
        @close="previewVisible = false"
      />
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import MapGuideCard, { type MapGuidePoint } from '@/components/MapGuideCard.vue'
import { publicResourceDetail } from '@/api/public'
import type { TourResource } from '@/types'

const route = useRoute()
const detail = ref<TourResource>()
const previewVisible = ref(false)
const previewIndex = ref(0)
const galleryImages = computed(() => (detail.value?.imageUrls || '').split(',').map((item) => item.trim()).filter(Boolean))
const guidePoints = computed<MapGuidePoint[]>(() => {
  if (!detail.value) return []
  return [{
    id: detail.value.id,
    name: detail.value.name,
    address: detail.value.address,
    longitude: detail.value.longitude,
    latitude: detail.value.latitude,
    coverImage: detail.value.coverImage
  }]
})
function openPreview(index: number) {
  previewIndex.value = index
  previewVisible.value = true
}
onMounted(async () => {
  detail.value = await publicResourceDetail(route.params.id as string)
})
</script>
