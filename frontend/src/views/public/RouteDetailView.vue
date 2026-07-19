<template>
  <section class="detail-wrap" v-if="detail">
    <img class="detail-cover" :src="detail.coverImage" alt="" />
    <div class="detail-content">
      <h1>{{ detail.name }}</h1>
      <div class="meta">
        <el-tag>{{ detail.theme }}</el-tag>
        <span>{{ detail.duration }}</span>
        <span>{{ detail.recommendSeason }}</span>
      </div>
      <p class="lead">{{ detail.summary }}</p>
      <MapGuideCard title="路线地图导览" eyebrow="路线导览" :points="guidePoints" />
      <article class="rich-text">{{ detail.detail }}</article>
      <div class="section-title">路线包含资源</div>
      <div class="mini-grid">
        <article v-for="item in resources" :key="item.id" @click="$router.push(`/resources/${item.id}`)">
          <img :src="item.coverImage" alt="" />
          <strong>{{ item.name }}</strong>
        </article>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import MapGuideCard, { type MapGuidePoint } from '@/components/MapGuideCard.vue'
import { publicRouteDetail, publicRouteResources } from '@/api/public'
import type { TourResource, TourRoute } from '@/types'

const route = useRoute()
const detail = ref<TourRoute>()
const resources = ref<TourResource[]>([])
const guidePoints = computed<MapGuidePoint[]>(() => resources.value.map((item) => ({
  id: item.id,
  name: item.name,
  address: item.address,
  longitude: item.longitude,
  latitude: item.latitude,
  coverImage: item.coverImage
})))
onMounted(async () => {
  detail.value = await publicRouteDetail(route.params.id as string)
  resources.value = await publicRouteResources(route.params.id as string)
})
</script>
