<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  type: { type: String, default: 'line' }, // line | bar | pie
  categories: { type: Array, default: () => [] },
  series: { type: Array, default: () => [] },
  pieItems: { type: Array, default: () => [] },
  height: { type: String, default: '280px' },
})

const elRef = ref(null)
let chart = null

const palette = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399', '#13c2c2', '#722ed1', '#eb2f96']

function buildOption() {
  if (props.type === 'pie') {
    return {
      color: palette,
      tooltip: { trigger: 'item' },
      legend: { bottom: 0, type: 'scroll' },
      series: [
        {
          type: 'pie',
          radius: ['36%', '62%'],
          center: ['50%', '46%'],
          itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
          label: { formatter: '{b}\n{d}%' },
          data: (props.pieItems || []).map((it) => ({
            name: it.name,
            value: Number(it.value) || 0,
          })),
        },
      ],
    }
  }

  const isBar = props.type === 'bar'
  return {
    color: palette,
    tooltip: { trigger: 'axis' },
    legend: { top: 0 },
    grid: { left: 48, right: 16, top: 36, bottom: 32 },
    xAxis: {
      type: 'category',
      data: props.categories || [],
      axisLabel: { hideOverlap: true },
    },
    yAxis: { type: 'value', splitLine: { lineStyle: { type: 'dashed' } } },
    series: (props.series || []).map((s) => ({
      name: s.name,
      type: isBar ? 'bar' : 'line',
      smooth: !isBar,
      barMaxWidth: 28,
      areaStyle: isBar ? undefined : { opacity: 0.08 },
      data: (s.data || []).map((v) => Number(v) || 0),
    })),
  }
}

function render() {
  if (!elRef.value) return
  if (!chart) chart = echarts.init(elRef.value)
  chart.setOption(buildOption(), true)
}

function onResize() {
  chart?.resize()
}

onMounted(() => {
  render()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  chart?.dispose()
  chart = null
})

watch(
  () => [props.type, props.categories, props.series, props.pieItems],
  () => render(),
  { deep: true },
)
</script>

<template>
  <div ref="elRef" class="stat-chart" :style="{ height }" />
</template>

<style scoped>
.stat-chart {
  width: 100%;
}
</style>
