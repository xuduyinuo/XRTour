<template>
  <div class="knowledge-graph-panel">
    <div v-if="!graph.nodes.length" class="graph-empty">
      <el-empty description="暂无可展示的知识图谱数据" />
    </div>
    <div v-else ref="chartRef" class="knowledge-graph-canvas" :style="{ height }"></div>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts/core'
import { GraphChart } from 'echarts/charts'
import { LegendComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import type { KnowledgeGraph, KnowledgeGraphLink, KnowledgeGraphNode } from '@/types'

echarts.use([GraphChart, LegendComponent, TooltipComponent, CanvasRenderer])

const props = withDefaults(defineProps<{
  graph: KnowledgeGraph
  height?: string
}>(), {
  height: '620px'
})

const emit = defineEmits<{
  (event: 'node-click', node: KnowledgeGraphNode): void
  (event: 'link-click', link: KnowledgeGraphLink): void
}>()

const chartRef = ref<HTMLDivElement>()
let chart: echarts.ECharts | undefined

onMounted(() => {
  window.addEventListener('resize', resize)
  render()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  chart?.dispose()
})

watch(() => props.graph, render, { deep: true })

async function render() {
  await nextTick()
  if (!chartRef.value || !props.graph.nodes.length) {
    chart?.dispose()
    chart = undefined
    return
  }
  chart ||= echarts.init(chartRef.value)
  chart.off('click')
  chart.on('click', (params) => {
    if (params.dataType === 'node') {
      emit('node-click', params.data as KnowledgeGraphNode)
    }
    if (params.dataType === 'edge') {
      emit('link-click', params.data as KnowledgeGraphLink)
    }
  })
  chart.setOption({
    color: ['#1f6edb', '#18a058', '#d97706', '#8b5cf6', '#0891b2', '#64748b'],
    tooltip: {
      trigger: 'item',
      formatter(params: { dataType?: string; data: KnowledgeGraphNode | KnowledgeGraphLink }) {
        if (params.dataType === 'edge') {
          const link = params.data as KnowledgeGraphLink
          return `<strong>${link.relationLabel || link.relationType}</strong><br/>${link.description || ''}`
        }
        const node = params.data as KnowledgeGraphNode
        return `<strong>${node.name}</strong><br/>${node.summary || node.tags || ''}`
      }
    },
    legend: [{ top: 8, data: props.graph.categories.map((item) => item.name) }],
    series: [
      {
        type: 'graph',
        layout: 'force',
        roam: true,
        draggable: true,
        categories: props.graph.categories,
        data: props.graph.nodes.map((node) => ({
          ...node,
          value: node.summary || node.tags,
          label: { show: true, formatter: node.name, color: '#1f2937' },
          itemStyle: { opacity: node.status === 1 ? 1 : .42 }
        })),
        links: props.graph.links.map((link) => ({
          ...link,
          label: { show: true, formatter: link.relationLabel || link.relationType },
          lineStyle: { opacity: link.status === 1 ? .72 : .25, width: link.status === 1 ? 1.6 : 1, curveness: .16 }
        })),
        edgeSymbol: ['none', 'arrow'],
        edgeSymbolSize: 8,
        force: { repulsion: 360, edgeLength: [90, 180], gravity: .08 },
        emphasis: { focus: 'adjacency', lineStyle: { width: 3 } }
      }
    ]
  })
}

function resize() {
  chart?.resize()
}
</script>
