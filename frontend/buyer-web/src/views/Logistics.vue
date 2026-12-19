<template>
  <section class="order-space">
    <header class="order-heading">
      <h1>物流跟踪</h1>
      <router-link :to="'/orders/' + route.params.orderId"
        >← 订单详情</router-link
      >
    </header>
    <div class="order-panel tracking" v-loading="loading">
      <template v-if="trace">
        <h2>{{ trace.shippingCompany }}　{{ trace.trackingNo }}</h2>
        <div class="tracking-grid">
          <div v-if="mapPoints" class="route-map">
            <b>运输路线示意</b>
            <svg
              v-if="mapPoints"
              viewBox="0 0 600 220"
              role="img"
              aria-label="物流路线"
              class="map"
            >
              <polyline
                :points="mapPoints.poly"
                fill="none"
                stroke="#ff803b"
                stroke-width="3"
              />
              <circle
                v-for="(p, i) in mapPoints.dots"
                :key="i"
                :cx="p.x"
                :cy="p.y"
                r="6"
                :fill="i === mapPoints.dots.length - 1 ? '#f56c6c' : '#ff803b'"
              />
              <circle
                v-if="mapPoints.cur"
                :cx="mapPoints.cur.x"
                :cy="mapPoints.cur.y"
                r="8"
                fill="#c34500"
                stroke="#fff"
                stroke-width="2"
              />
            </svg>
            <p>
              {{ trace.nodes[0]?.location }} →
              {{ trace.nodes.at(-1)?.location }}
            </p>
          </div>
          <el-timeline style="margin-top: 16px">
            <el-timeline-item
              v-for="(n, i) in [...(trace.nodes || [])].reverse()"
              :type="i ? 'info' : 'primary'"
              :key="i"
              :timestamp="dateText(n.time)"
            >
              {{ n.location }} — {{ n.description }}
            </el-timeline-item>
          </el-timeline>
        </div>
        <el-empty v-if="!trace.nodes?.length" description="暂无物流节点" />
      </template>
      <el-empty v-else-if="!loading" description="暂时没有物流信息" />
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { dateText } from '../utils/orders'
import '../styles/orders.css'
import http from '../api'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const trace = ref(null)

const mapPoints = computed(() => {
  const t = trace.value
  if (!t?.nodes?.length) return null
  const pts = t.nodes.filter((n) => n.lat != null && n.lng != null)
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
  const cur =
    t.currentLat != null && t.currentLng != null
      ? { x: toX(t.currentLng), y: toY(t.currentLat) }
      : null
  return { poly, dots, cur }
})

onMounted(async () => {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  loading.value = true
  try {
    trace.value = await http.get(
      `/trade/orders/${route.params.orderId}/logistics`,
    )
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.map {
  background: #f0f2f5;
  border-radius: 12px;
  max-width: 100%;
}
</style>
