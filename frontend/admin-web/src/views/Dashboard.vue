<template>
  <div class="overview">
    <div class="headline">
      <h1>平台概览</h1>
      <el-button type="primary" plain :loading="busy" @click="load"
        ><RefreshCw v-if="!busy" :size="16" />刷新数据</el-button
      >
    </div>
    <p role="alert" v-if="failed.length">
      {{ failed.join('、') }}加载失败，请刷新重试
    </p>
    <div class="kpis">
      <component
        :is="can(path) ? 'router-link' : 'div'"
        v-for="[name, value, icon, color, path] in indicators"
        :key="name"
        :to="can(path) ? path : undefined"
        class="panel kpi"
        :style="{ '--tone': color }"
      >
        <i><component :is="icon" /></i>
        <div>
          {{ name }}<strong>{{ format(value) }}</strong>
        </div>
      </component>
    </div>
    <div class="boards">
      <section class="panel">
        <h2>订单状态分布</h2>
        <div class="distribution">
          <div
            class="ring"
            :style="{ background: gradient }"
            aria-hidden="true"
          >
            <div>
              <strong>{{ format(data.stats?.orderCount) }}</strong>订单总数
            </div>
          </div>
          <div class="legend">
            <div v-for="[name, value, color] in segments" :key="name">
              <span :style="{ background: color }" />{{ name
              }}<b>{{ format(value) }}</b>
            </div>
          </div>
        </div>
      </section>
      <section class="panel">
        <h2>待处理事项</h2>
        <router-link
          class="task"
          v-for="[key, name, path, icon, color] in tasks"
          :key="key"
          :to="path"
          :style="{ '--tone': color }"
          ><i><component :is="icon" /></i>{{ name
          }}<b>{{ format(data[key]?.total) }}</b
          ><ChevronRight :size="18"
        /></router-link>
        <p v-if="!tasks.length">当前账号没有可处理的事项</p>
      </section>
      <section class="panel">
        <h2>微服务健康状态</h2>
        <div class="health" v-if="services.length">
          <div
            v-for="[name, status, icon] in services"
            :key="name"
            :class="{ up: status === 'UP' }"
          >
            <component :is="icon" :size="21" />
            <div>
              {{ name
              }}<small>{{
                status === 'UP'
                  ? '正常'
                  : status === 'DOWN'
                    ? '异常'
                    : status || '未知'
              }}</small>
            </div>
          </div>
        </div>
        <p v-else>{{ busy ? '正在读取服务状态…' : '暂无服务状态' }}</p>
      </section>
      <section class="panel">
        <h2>异常任务</h2>
        <div
          v-for="[key, name, tab] in exceptions"
          :key="key"
          class="task alarm"
          :class="{ quiet: data.robust?.[key] === 0 }"
        >
          <i><TriangleAlert /></i>{{ name
          }}<b>{{ format(data.robust?.[key]) }}</b>
          <router-link
            v-if="can('/outbox')"
            :to="{ path: '/outbox', query: { tab } }"
            >查看任务</router-link
          >
        </div>
      </section>
    </div>
  </div>
  <RoleAgentPanel api-prefix="/search/agent/platform" title="平台运营 Agent" />
</template>
<script setup>
import { ElButton } from 'element-plus'
import { ref, computed, inject, onMounted, onBeforeUnmount } from 'vue'
import {
  ShoppingCart,
  CreditCard,
  Truck,
  Boxes,
  ClipboardCheck,
  RotateCcw,
  Headset,
  ChevronRight,
  TriangleAlert,
  RefreshCw,
  Network,
  Search,
  Users,
  ShoppingBag,
  ClipboardList,
  Megaphone,
  Server,
} from '@lucide/vue'
import http from '../api'
import RoleAgentPanel from '../components/RoleAgentPanel.vue'
const paths = inject('adminPaths')
const can = (path) => paths.value.includes(path.split('?')[0])
const data = ref({}),
  busy = ref(false),
  failed = ref([])
const format = (n) => (n == null ? '—' : Number(n).toLocaleString('zh-CN'))
const indicators = computed(() => [
  [
    '订单总数',
    data.value.stats?.orderCount,
    ShoppingCart,
    'var(--hc-accent)',
    '/orders?status=all',
  ],
  [
    '待支付',
    data.value.stats?.createdCount,
    CreditCard,
    '#009e89',
    '/orders?status=CREATED',
  ],
  ['待发货', data.value.stats?.paidCount, Truck, '#d98a00', '/orders'],
  ['低库存 SKU (<10)', data.value.low, Boxes, '#df3649', '/inventory?tab=low'],
])
const segments = computed(() => {
  const s = data.value.stats || {}
  const other =
    s.orderCount == null
      ? null
      : Math.max(
          0,
          s.orderCount -
            s.createdCount -
            s.paidCount -
            s.shippedCount -
            s.completedCount,
        )
  return [
    ['待支付', s.createdCount, '#41cbb5'],
    ['待发货', s.paidCount, '#ffbe36'],
    ['运输中', s.shippedCount, '#8bcefa'],
    ['已完成', s.completedCount, 'var(--hc-accent)'],
    ['其他', other, '#9ba5af'],
  ]
})
const gradient = computed(() => {
  const total = data.value.stats?.orderCount
  if (!total) return 'var(--hc-line)'
  let at = 0
  return (
    'conic-gradient(' +
    segments.value
      .filter(([, n]) => n > 0)
      .map(([, n, color]) => {
        const start = at
        at += (100 * n) / total
        const end = at - Math.min(0.45, (at - start) * 0.08)
        return (
          color + ' ' + start + '% ' + end + '%, white ' + end + '% ' + at + '%'
        )
      })
      .join(',') +
    ')'
  )
})
const tasks = [
  [
    'audit',
    '商品审核',
    '/audit',
    ClipboardCheck,
    'var(--hc-accent)',
    '/products/admin/platform/products/pending',
  ],
  [
    'sale',
    '售后待审核',
    '/aftersale?status=PENDING',
    RotateCcw,
    '#009e89',
    '/aftersale/admin/requests',
    'PENDING',
  ],
  [
    'chat',
    '待回复咨询',
    '/consult',
    Headset,
    '#8651db',
    '/aftersale/admin/consults',
    'WAITING',
  ],
].filter(([, , path]) => can(path))
const exceptions = [
  ['outboxDead', 'Outbox 死信', 'outbox'],
  ['payPostDead', '支付补偿失败', 'paypost'],
]
const names = {
  gateway: ['网关', Network],
  'identity-service': ['身份服务', Users],
  'product-service': ['商品服务', ShoppingBag],
  'trade-service': ['交易服务', ClipboardList],
  'inventory-service': ['库存服务', Boxes],
  'promotion-service': ['营销服务', Megaphone],
  'search-service': ['搜索服务', Search],
  'aftersale-service': ['售后服务', Headset],
}
const services = computed(() =>
  Object.entries(data.value.health || {}).map(([key, status]) => [
    names[key]?.[0] || key,
    status,
    names[key]?.[1] || Server,
  ]),
)
const controller = new AbortController()
onBeforeUnmount(() => controller.abort())
onMounted(load)
async function load() {
  if (busy.value) return
  busy.value = true
  failed.value = []
  const signal = controller.signal
  const get = (url, params) => http.get(url, { params, signal, timeout: 12000 })
  async function health() {
    const response = await fetch('/api/admin/health', {
      signal: AbortSignal.any([signal, AbortSignal.timeout(12000)]),
      headers: {
        Authorization: 'Bearer ' + localStorage.getItem('admin_token'),
      },
    })
    if (!response.ok) throw Error()
    const result = await response.json()
    if (result.code) throw Error()
    return result.data ?? result
  }
  async function read(key, label, request) {
    try {
      data.value[key] = await request()
    } catch {
      data.value[key] = null
      failed.value.push(label)
    }
  }
  await Promise.all([
    read('stats', '订单统计', () => get('/trade/admin/stats')),
    read('low', '低库存', () =>
      get('/inventory/admin/low-stock/count', { threshold: 10 }),
    ),
    read('robust', '异常任务', () => get('/trade/admin/robustness-stats')),
    read('health', '服务健康', health),
    ...tasks.map(([key, label, , , , url, status]) =>
      read(key, label, () => get(url, { status, page: 1, size: 1 })),
    ),
  ])
  busy.value = false
}
</script>
<style scoped>
.overview {
  --gap: clamp(12px, 1.15vw, 20px);
  font-size: 15px;
}
.headline,
.kpi,
.task,
.legend > div,
.health > div,
.distribution {
  display: flex;
  align-items: center;
  gap: 14px;
}
.headline {
  justify-content: space-between;
}
.headline svg {
  margin-right: 7px;
}
h1,
h2 {
  margin: 0;
  color: var(--hc-text);
}
h1 {
  font-size: 28px;
}
h2 {
  font-size: 19px;
  margin-bottom: 12px;
}
.kpis,
.boards,
.health {
  display: grid;
  gap: var(--gap);
}
.kpis {
  grid-template-columns: repeat(4, minmax(0, 1fr));
  margin: var(--gap) 0;
}
.boards {
  grid-template-columns: minmax(0, 1.36fr) minmax(310px, 1fr);
  margin-bottom: var(--gap);
}
.panel {
  background: var(--hc-surface);
  border: 1px solid var(--hc-line);
  border-radius: var(--hc-radius);
  box-shadow: var(--hc-shadow);
  padding: 19px;
}
.kpi {
  font-weight: 600;
}
a {
  color: inherit;
  text-decoration: none;
}
a.panel:hover {
  border-color: var(--hc-accent);
}
i {
  display: grid;
  place-items: center;
  width: 46px;
  height: 46px;
  border-radius: 12px;
  background: color-mix(in srgb, var(--tone) 11%, white);
  color: var(--tone);
  flex-shrink: 0;
}
i svg {
  width: 25px;
  height: 25px;
}
strong {
  display: block;
  font-size: clamp(26px, 2.3vw, 38px);
  line-height: 1.15;
  margin-top: 5px;
  color: var(--hc-text);
}
.distribution {
  justify-content: space-around;
  padding: 6px 0;
}
.ring {
  display: grid;
  place-items: center;
  width: 44%;
  max-width: 218px;
  aspect-ratio: 1;
  border-radius: 50%;
}
.ring div {
  width: 68%;
  aspect-ratio: 1;
  background: white;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  color: var(--hc-muted);
  font-size: 14px;
}
.legend {
  width: 40%;
}
.legend > div {
  height: 36px;
  gap: 10px;
}
.legend span {
  width: 13px;
  height: 13px;
  border-radius: 4px;
}
.legend b,
.task b {
  margin-left: auto;
  font-variant-numeric: tabular-nums;
}
.task {
  min-height: 70px;
  font-weight: 600;
}
.task + .task {
  border-top: 1px solid var(--hc-line);
}
.task b {
  font-size: 22px;
  color: var(--hc-primary);
}
.task:hover {
  background: var(--hc-soft);
}
.alarm {
  --tone: #e03145;
}
.alarm.quiet {
  --tone: var(--hc-muted);
}
.alarm b {
  color: var(--tone);
}
.alarm a {
  font-size: 13px;
  padding: 6px 10px;
  color: var(--hc-strong);
  border: 1px solid var(--hc-accent);
  border-radius: 7px;
}
.health {
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}
.health > div {
  padding: 12px 8px;
  gap: 8px;
  border-radius: 9px;
  background: #fff2ed;
  font-weight: 600;
  font-size: 14px;
  justify-content: center;
  overflow-wrap: anywhere;
}
.health .up {
  background: #f5f8f4;
}
.health small {
  display: block;
  margin-top: 4px;
  font-weight: 400;
  color: var(--hc-muted);
}
.health small:before {
  content: '';
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #e03145;
  margin-right: 6px;
}
.up small:before {
  background: #16a35d;
}
[role='alert'] {
  color: #aa3616;
}
@media (max-width: 1200px) {
  .panel {
    padding: 14px;
  }
  .kpi,
  .task {
    gap: 9px;
    font-size: 14px;
  }
  i {
    width: 37px;
    height: 37px;
  }
  .health > div {
    font-size: 13px;
    gap: 5px;
    padding: 12px 4px;
  }
  .health svg {
    width: 16px;
  }
  .task {
    min-height: 64px;
  }
  .ring strong {
    font-size: 23px;
  }
  .alarm a {
    padding: 5px;
  }
  .overview {
    font-size: 14px;
  }
}
@media (max-width: 980px) {
  .kpis {
    grid-template-columns: repeat(2, 1fr);
  }
  .boards {
    grid-template-columns: 100%;
  }
  .health {
    grid-template-columns: repeat(2, 1fr);
  }
}
@media (max-width: 560px) {
  h1 { font-size: 20px; }
  h2 { font-size: 16px; }
  .kpis, .boards, .health { gap: 10px; }
  .kpi { padding: 10px; }
  .distribution { flex-wrap: wrap; justify-content: center; }
  .legend { min-width: 110px; }
}
</style>
