<template>
  <section class="map-guide-card">
    <div class="map-guide-head">
      <div>
        <p>{{ eyebrow }}</p>
        <h2>{{ title }}</h2>
      </div>
      <el-tag v-if="validPoints.length" type="success">{{ validPoints.length }} 个导览点</el-tag>
      <el-tag v-else type="info">暂无坐标</el-tag>
    </div>

    <el-empty v-if="!validPoints.length" description="暂无坐标信息，暂不能显示地图导览" />
    <template v-else>
      <div ref="mapEl" class="map-guide-canvas"></div>
      <div v-if="points.length > 1" class="map-guide-stops">
        <button
          v-for="(point, index) in points"
          :key="point.id"
          type="button"
          :class="{ invalid: !point.valid }"
          @click="focusPoint(point)"
        >
          <span>{{ index + 1 }}</span>
          <div>
            <strong>{{ point.name }}</strong>
            <small>{{ point.address || (point.valid ? '已标注坐标' : '暂无坐标') }}</small>
          </div>
        </button>
      </div>
    </template>
  </section>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, ref, watch } from 'vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'

export interface MapGuidePoint {
  id: number | string
  name: string
  address?: string
  longitude?: string
  latitude?: string
  coverImage?: string
}

interface NormalizedPoint extends MapGuidePoint {
  lng: number
  lat: number
  valid: boolean
}

const props = withDefaults(defineProps<{
  title: string
  eyebrow?: string
  points: MapGuidePoint[]
}>(), {
  eyebrow: '地图导览'
})

const mapEl = ref<HTMLDivElement>()
let map: L.Map | undefined
let markerLayer: L.LayerGroup | undefined
let routeLine: L.Polyline | undefined
const markerMap = new Map<string | number, L.Marker>()

const points = computed<NormalizedPoint[]>(() => props.points.map(normalizePoint))
const validPoints = computed(() => points.value.filter(point => point.valid))

watch(() => props.points, renderMap, { deep: true, immediate: true })

onBeforeUnmount(() => {
  map?.remove()
  map = undefined
})

async function renderMap() {
  await nextTick()
  if (!mapEl.value || !validPoints.value.length) {
    map?.remove()
    map = undefined
    return
  }
  if (!map) {
    map = L.map(mapEl.value, { zoomControl: true, attributionControl: true })
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 18,
      attribution: '&copy; OpenStreetMap contributors'
    }).addTo(map)
  }
  markerLayer?.clearLayers()
  if (routeLine) {
    routeLine.remove()
    routeLine = undefined
  }
  markerMap.clear()
  markerLayer = markerLayer || L.layerGroup().addTo(map)
  validPoints.value.forEach((point, index) => {
    const marker = L.marker([point.lat, point.lng], { icon: numberedIcon(index + 1) })
      .bindPopup(`<strong>${escapeHtml(point.name)}</strong><br>${escapeHtml(point.address || '')}`)
      .addTo(markerLayer as L.LayerGroup)
    markerMap.set(point.id, marker)
  })
  if (validPoints.value.length > 1) {
    routeLine = L.polyline(validPoints.value.map(point => [point.lat, point.lng]), {
      color: '#2473e6',
      weight: 4,
      opacity: .72
    }).addTo(map)
    map.fitBounds(routeLine.getBounds(), { padding: [28, 28] })
  } else {
    const point = validPoints.value[0]
    map.setView([point.lat, point.lng], 14)
  }
  setTimeout(() => map?.invalidateSize(), 0)
}

function focusPoint(point: NormalizedPoint) {
  if (!point.valid || !map) return
  map.setView([point.lat, point.lng], 15)
  markerMap.get(point.id)?.openPopup()
}

function normalizePoint(point: MapGuidePoint): NormalizedPoint {
  const lng = Number(point.longitude)
  const lat = Number(point.latitude)
  const valid = Number.isFinite(lng) && Number.isFinite(lat) && lng >= -180 && lng <= 180 && lat >= -90 && lat <= 90
  return { ...point, lng, lat, valid }
}

function numberedIcon(index: number) {
  return L.divIcon({
    className: 'map-guide-marker',
    html: `<span>${index}</span>`,
    iconSize: [30, 30],
    iconAnchor: [15, 30],
    popupAnchor: [0, -28]
  })
}

function escapeHtml(value: string) {
  return value
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;')
}
</script>
