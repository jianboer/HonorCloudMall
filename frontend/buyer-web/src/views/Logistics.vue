<template>
  <el-card v-loading="loading">
    <template v-if="trace">
      <h3>{{ trace.shippingCompany }} · {{ trace.trackingNo }}</h3>
      <svg v-if="mapPoints" width="600" height="220" class="map">
        <polyline :points="mapPoints.poly" fill="none" stroke="#409eff" stroke-width="3" />
        <circle
          v-for="(p, i) in mapPoints.dots"
          :key="i"
          :cx="p.x"
          :cy="p.y"
          r="6"
          :fill="i === mapPoints.dots.length - 1 ? '#f56c6c' : '#409eff'"
        />
        <circle v-if="mapPoints.cur" :cx="mapPoints.cur.x" :cy="mapPoints.cur.y" r="8" fill="#e6a23c" stroke="#fff" stroke-width="2" />
      </svg>
      <el-timeline style="margin-top:16px">
        <el-timeline-item v-for="(n, i) in trace.nodes" :key="i" :timestamp="n.time">
          {{ n.location }} — {{ n.description }}
        </el-timeline-item>
      </el-timeline>
    </template>
  </el-card>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const trace = ref(null)

const mapPoints = computed(() => {
  const t = trace.value
  if (!t?.nodes?.length) return null
  const pts = t.nodes.filter((n) => n.lat != null)
  if (pts.length < 2) return null
  const lats = pts.map((p) => p.lat)
  const lngs = pts.map((p) => p.lng)
  const minLat = Math.min(...lats) - 1
  const maxLat = Math.max(...lats) + 1
  const minLng = Math.min(...lngs) - 1
  const maxLng = Math.max(...lngs) + 1
  const toX = (lng) => 40 + ((lng - minLng) / (maxLng - minLng)) * 520
  const toY = (lat) => 200 - ((lat - minLat) / (maxLat - minLat)) * 160
  const dots = pts.map((p) => ({ x: toX(p.lng), y: toY(p.lat) }))
  const poly = dots.map((d) => `${d.x},${d.y}`).join(' ')
  const cur = t.currentLat != null
    ? { x: toX(t.currentLng), y: toY(t.currentLat) }
    : null
  return { poly, dots, cur }
})

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  loading.value = true
  try {
    trace.value = await http.get(`/trade/orders/${route.params.orderId}/logistics`)
  } catch (e) {
    ElMessage.error(e.message)
  } finally { loading.value = false }
})
</script>

<style scoped>
.map { background: #f0f2f5; border-radius: 12px; max-width: 100%; }
</style>