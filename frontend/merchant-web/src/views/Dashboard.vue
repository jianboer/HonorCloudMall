<template>
  <div class="dash" v-loading="loading">
    <div class="heading">
      <h1>经营概览</h1>
      <span v-if="shop" :title="shop.intro"
        >{{ shop.name }} · {{ shop.status === 1 ? '营业中' : '休息中' }}</span
      >
      <small class="updated" v-if="updated" role="status"
        >更新于 {{ updated }}</small
      ><button @click="load" :disabled="loading">
        <RefreshCw :size="15" />刷新数据
      </button>
    </div>
    <small v-if="failed.length" role="alert"
      >{{ failed.join('、') }}加载失败，请刷新重试</small
    >
    <div class="kpis">
      <section v-for="[icon, label, value, sub] in metrics" :key="label">
        <i><component :is="icon" /></i>
        <div>
          {{ label }}<strong>{{ value ?? '—' }}</strong
          ><small>{{ sub }}</small>
        </div>
      </section>
    </div>
    <div class="split">
      <section class="trend">
        <h2>
          订单金额 <span>按下单先后 · 共 {{ points.length }} 笔</span
          ><select v-model.number="limit" aria-label="订单样本数量">
            <option v-for="n in [5, 10, 20]" :key="n" :value="n">
              最近 {{ n }} 笔
            </option>
          </select>
        </h2>
        <div class="plot" v-if="points.length">
          <div class="tick" v-for="n in 5" :key="n">
            <span>{{ (5 - n) * step }}</span>
          </div>
          <svg
            viewBox="0 0 100 100"
            preserveAspectRatio="none"
            aria-hidden="true"
          >
            <defs>
              <linearGradient id="wash" x2="0" y2="1">
                <stop stop-color="currentColor" stop-opacity=".46" />
                <stop offset="1" stop-color="currentColor" stop-opacity=".04" />
              </linearGradient>
            </defs>
            <path
              v-if="points.length > 1"
              :d="'M' + line + ' L100,100 L0,100Z'"
              fill="url(#wash)"
            />
            <polyline
              :points="line"
              stroke="currentColor"
              stroke-width="3"
              stroke-linejoin="round"
              vector-effect="non-scaling-stroke"
              fill="none"
            />
          </svg>
          <el-tooltip
            v-for="(o, j) in points"
            :key="o.id"
            :content="date(o) + ' · ' + money(o.payAmount)"
            placement="top"
          >
            <button
              class="dot"
              @click="selected = o"
              aria-haspopup="dialog"
              :style="{ left: o.x + '%', top: o.y + '%' }"
              :aria-label="
                '查看订单 ' + o.orderNo + ' ' + date(o) + money(o.payAmount)
              "
            >
              <span
                v-if="
                  (j % Math.ceil(points.length / 5) === 0 &&
                    points.length - 1 - j >= Math.ceil(points.length / 6)) ||
                  j === points.length - 1
                "
                :style="{ top: (100 - o.y) * 1.42 + 15 + 'px' }"
                >第 {{ j + 1 }} 笔</span
              >
            </button></el-tooltip
          >
        </div>
        <p v-else>
          {{
            !can('/orders')
              ? '当前账号未开放订单查看权限'
              : orders
                ? '暂无订单'
                : '暂无订单数据'
          }}
        </p>
      </section>
      <section>
        <h2>待办事项</h2>
        <router-link
          v-for="[url, icon, label, count] in tasks"
          :key="url"
          :to="url === '/reviews' ? '/reviews?reply=pending' : url"
          class="task"
          ><i><component :is="icon" /></i>{{ label }}<b>{{ count ?? '—' }}</b
          ><ChevronRight :size="16"
        /></router-link>
        <button class="task" @click="inventory = true">
          <i><Boxes /></i>低库存规格<b>{{ stock?.length ?? '—' }}</b
          ><ChevronRight :size="16" />
        </button>
      </section>
    </div>
    <div class="split">
      <section>
        <h2>
          最近订单<router-link v-if="can('/orders')" to="/orders"
            >订单管理 →</router-link
          >
        </h2>
        <table v-if="orders?.length">
          <thead>
            <tr>
              <th>订单编号</th>
              <th>订单金额</th>
              <th>下单时间</th>
              <th>状态</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="o in orders.slice(0, 3)" :key="o.id">
              <td>
                <button
                  class="order-link"
                  @click="selected = o"
                  aria-haspopup="dialog"
                >
                  {{ o.orderNo }}
                </button>
              </td>
              <td>{{ money(o.payAmount) }}</td>
              <td>{{ date(o).slice(5, 16) }}</td>
              <td>
                <em :class="{ pending: o.status === 'PAID' }">{{
                  statuses[o.status] || o.status
                }}</em>
              </td>
            </tr>
          </tbody>
        </table>
        <p v-else>{{ orders ? '暂无订单' : '暂无可显示的订单数据' }}</p>
      </section>
      <section>
        <h2>快捷入口</h2>
        <p v-if="!links.length">当前账号暂无快捷入口</p>
        <div class="links">
          <router-link
            v-for="[url, icon, label] in links"
            :key="url"
            :to="url === '/products' ? '/products?action=publish' : url"
            ><component :is="icon" />{{ label }}</router-link
          >
        </div>
      </section>
    </div>
    <el-dialog
      :model-value="!!selected"
      title="订单摘要"
      width="min(460px,90vw)"
      @close="selected = null"
    >
      <el-descriptions v-if="selected" :column="1" border>
        <el-descriptions-item label="订单编号">{{
          selected.orderNo
        }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">{{
          statuses[selected.status] || selected.status
        }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{
          date(selected)
        }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">{{
          money(selected.payAmount)
        }}</el-descriptions-item>
        <el-descriptions-item label="运费">{{
          money(selected.shippingFee)
        }}</el-descriptions-item>
        <el-descriptions-item label="抵扣积分">{{
          selected.pointsUsed ?? '—'
        }}</el-descriptions-item>
      </el-descriptions>
      <template #footer
        ><el-button @click="selected = null">关闭</el-button
        ><el-button
          v-if="selected?.status === 'PAID'"
          type="primary"
          @click="$router.push('/orders')"
          >前往待发货列表</el-button
        ></template
      >
    </el-dialog>
    <el-dialog
      v-model="inventory"
      title="低库存预警"
      width="min(560px,90vw)"
      @closed="resetStock"
    >
      <p>可用库存少于 10 件 · {{ stock?.length ?? '—' }} 个规格</p>
      <div v-if="stock?.length" class="stock-filter">
        <el-input
          v-model.trim="keyword"
          clearable
          placeholder="搜索规格编号"
          aria-label="搜索规格编号"
        /><el-checkbox v-model="onlyOut"
          >只看缺货（{{ outCount }}）</el-checkbox
        >
      </div>
      <el-table
        :data="filteredStock"
        max-height="350"
        :empty-text="
          !stock
            ? '库存数据暂不可用'
            : stock.length
              ? '没有符合条件的规格'
              : '暂无低库存商品'
        "
      >
        <el-table-column prop="skuId" label="规格编号" min-width="170" />
        <el-table-column prop="available" label="可用" sortable
          ><template #default="{ row }"
            ><el-tag :type="row.available <= 0 ? 'danger' : 'warning'">{{
              row.available <= 0 ? '缺货' : row.available + ' 件'
            }}</el-tag></template
          ></el-table-column
        >
        <el-table-column prop="locked" label="锁定" sortable />
      </el-table>
    </el-dialog>
  </div>
  <RoleAgentPanel api-prefix="/search/agent/merchant" title="店铺 Agent" />
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  Wallet,
  ClipboardList,
  Truck,
  Boxes,
  MessageCircle,
  ChevronRight,
  SquarePlus,
  Images,
  RefreshCw,
  Package,
} from '@lucide/vue'
import http, { merchantShopParams } from '../api'
import RoleAgentPanel from '../components/RoleAgentPanel.vue'
const allowed = JSON.parse(localStorage.getItem('merchant_menu_paths') || '[]')
const can = (url) => allowed.includes(url)
const shop = ref(),
  stats = ref(),
  stock = ref(),
  orders = ref(),
  reviews = ref(),
  inventory = ref(false),
  loading = ref(false),
  failed = ref([]),
  updated = ref(''),
  selected = ref(null),
  keyword = ref(''),
  onlyOut = ref(false),
  limit = ref(10)
const outCount = computed(
  () => stock.value?.filter((s) => s.available <= 0).length ?? 0,
)
const filteredStock = computed(() =>
  (stock.value || [])
    .filter(
      (s) =>
        (!onlyOut.value || s.available <= 0) &&
        String(s.skuId).includes(keyword.value),
    )
    .sort((a, b) => a.available - b.available),
)
function resetStock() {
  keyword.value = ''
  onlyOut.value = false
}
const statuses = {
  PAID: '待发货',
  CREATED: '待付款',
  SHIPPED: '已发货',
  COMPLETED: '已完成',
  CANCELLED: '已取消',
  CANCELED: '已取消',
  REFUNDED: '已退款',
  REFUNDING: '退款中',
  CLOSED: '已关闭',
}
const date = (o) => o.createdAt?.replace('T', ' ').slice(0, 16) || '—'
const money = (n) =>
  n == null
    ? '—'
    : '¥' +
      Number(n).toLocaleString('zh-CN', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
      })
const metrics = computed(() => {
  const s = stats.value || {}
  return [
    [Wallet, '本店成交额', money(s.revenue), '累计成交'],
    [
      ClipboardList,
      '相关订单',
      s.orderCount,
      '已完成 ' + (s.completedCount ?? '—') + ' 单',
    ],
    [
      Truck,
      '待发货',
      s.waitShipCount,
      '已支付及后续 ' + (s.paidCount ?? '—') + ' 单',
    ],
    [Package, '成交件数', s.productSkuSold, '累计销量'],
  ]
})
const tasks = computed(() =>
  [
    ['/orders', Truck, '待发货订单', stats.value?.waitShipCount],
    [
      '/reviews',
      MessageCircle,
      '待回复评价',
      reviews.value?.filter((r) => !r.merchantReply).length,
    ],
  ].filter(([url]) => can(url)),
)
const links = [
  ['/products', SquarePlus, '发布商品'],
  ['/orders', Truck, '订单发货'],
  ['/banners', Images, '店铺轮播'],
  ['/reviews', MessageCircle, '评价回复'],
].filter(([url]) => can(url))
const sample = computed(() =>
  (orders.value || []).slice(0, limit.value).reverse(),
)
const step = computed(() => {
  const v = Math.max(1, ...sample.value.map((o) => o.payAmount)) / 4
  const unit = 10 ** Math.max(0, Math.floor(Math.log10(v)) - 1)
  return Math.ceil(v / unit) * unit
})
const points = computed(() =>
  sample.value.map((o, j, a) => ({
    ...o,
    x: a.length === 1 ? 50 : (j * 100) / (a.length - 1),
    y: 100 - (o.payAmount * 25) / step.value,
  })),
)
const line = computed(() => points.value.map((o) => o.x + ',' + o.y).join(' '))
async function load() {
  loading.value = true
  failed.value = []
  updated.value = ''
  const labels = new Map([
    [shop, '店铺信息'],
    [stats, '经营统计'],
    [stock, '库存'],
    [orders, '订单'],
    [reviews, '评价'],
  ])
  async function read(target, url, extra) {
    try {
      const data = await http.get(url, { params: merchantShopParams(extra) })
      target.value = data?.records ?? data
    } catch {
      target.value = null
      failed.value.push(labels.get(target))
    }
  }
  await Promise.all([
    read(shop, '/merchant/shop'),
    read(stats, '/merchant/orders/stats'),
    read(stock, '/inventory/merchant/low-stock', { threshold: 10 }),
    can('/orders') && read(orders, '/merchant/orders', { page: 1, size: 20 }),
    can('/reviews') && read(reviews, '/merchant/reviews'),
  ])
  if (!failed.value.length)
    updated.value = new Date().toLocaleTimeString('zh-CN', { hour12: false })
  loading.value = false
}
onMounted(load)
</script>
<style scoped>
.dash {
  --accent: var(--hc-accent);
  --tint: var(--hc-soft);
  font-size: 15px;
}
.heading,
h2,
.task,
.kpis section,
.heading button {
  display: flex;
  align-items: center;
  gap: 12px;
}
h1,
h2 {
  margin: 0;
}
h1 {
  font-size: 27px;
}
h2 {
  font-size: 19px;
  margin-bottom: 14px;
}
.heading span,
h2 span,
small,
p {
  font-size: 13px;
  color: var(--hc-muted);
  font-weight: 400;
}
button,
select {
  font: inherit;
  cursor: pointer;
  border: 0;
  background: none;
  color: inherit;
  padding: 0;
}
.heading button,
select,
h2 a {
  margin-left: auto;
  font-size: 14px;
}
.heading button,
select {
  border: 1px solid var(--hc-line);
  border-radius: 8px;
  background: white;
  padding: 7px 12px;
}
.kpis,
.split,
.links {
  display: grid;
  gap: 16px;
  margin: 16px 0;
}
.kpis {
  grid-template-columns: repeat(4, 1fr);
}
.split {
  grid-template-columns: minmax(0, 2.15fr) minmax(255px, 1fr);
}
section {
  padding: 19px;
  background: white;
  border: 1px solid var(--hc-line);
  border-radius: 14px;
  box-shadow: var(--hc-shadow);
  min-width: 0;
}
.kpis section {
  align-items: flex-start;
  background: linear-gradient(125deg, var(--tint), white 85%);
  padding: 18px 14px;
  gap: 10px;
  font-weight: 600;
}
.kpis section:first-child {
  background: linear-gradient(115deg, var(--hc-accent), var(--hc-primary));
  color: white;
}
.kpis section:first-child small,
.kpis section:first-child i {
  color: white;
}
.kpis section:first-child i {
  background: #ffffff36;
}
i {
  display: grid;
  place-items: center;
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: var(--tint);
  color: var(--accent);
}
.kpis i {
  background: white;
}
strong {
  display: block;
  font-size: clamp(22px, 2vw, 32px);
  margin: 6px 0;
  letter-spacing: -0.5px;
}
a {
  text-decoration: none;
  color: var(--hc-strong);
}
.task {
  height: 63px;
  width: 100%;
  font-weight: 500;
  color: inherit;
  border-top: 1px solid var(--hc-line);
}
.task:hover,
.links a:hover,
.heading button:hover {
  background: var(--tint);
  color: var(--hc-strong);
}
.task b {
  margin-left: auto;
  font-size: 19px;
}
.task:last-child i {
  color: #c48800;
  background: #fff5dc;
}
.links {
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  margin: 0;
}
.links a {
  display: grid;
  justify-items: center;
  gap: 6px;
  background: color-mix(in srgb, var(--accent) 6%, white);
  padding: 12px 0;
  color: inherit;
  font-size: 14px;
  border-radius: 10px;
}
.links svg {
  color: var(--accent);
}
table {
  border-collapse: collapse;
  width: 100%;
  font-size: 14px;
  text-align: left;
}
th,
td {
  padding: 0 8px;
  height: 44px;
  white-space: nowrap;
}
th {
  background: var(--tint);
  height: 36px;
  font-weight: 500;
}
td {
  border-bottom: 1px solid var(--hc-line);
}
em {
  font: normal 13px var(--hc-font);
  background: var(--hc-bg);
  padding: 4px 8px;
  border-radius: 20px;
}
.pending {
  background: var(--tint);
  color: var(--hc-strong);
}
.plot {
  position: relative;
  margin: 24px 19px 28px 48px;
  height: 142px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  color: var(--accent);
}
.plot svg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  overflow: visible;
}
.tick {
  border-top: 1px dashed var(--hc-line);
  position: relative;
}
.tick span,
.dot span {
  position: absolute;
  font-size: 12px;
  color: var(--hc-muted);
}
.tick span {
  right: calc(100% + 10px);
  transform: translateY(-50%);
}
.dot {
  position: absolute;
  transform: translate(-50%, -50%);
  width: 9px;
  height: 9px;
  border: 2px solid;
  border-radius: 50%;
  background: white;
}
.dot:hover {
  background: var(--accent);
}
.dot span {
  left: 50%;
  white-space: nowrap;
  transform: translateX(-50%);
}
@media (max-width: 1190px) {
  .kpis,
  .split {
    gap: 10px;
  }
  .kpis i {
    width: 29px;
    height: 29px;
  }
  .kpis svg {
    width: 19px;
  }
  .kpis section {
    padding: 14px 8px;
    gap: 6px;
  }
  section {
    padding: 14px;
  }
  table {
    font-size: 12px;
  }
  td,
  th {
    padding: 0 3px;
  }
}
@media (max-width: 990px) {
  .split,
  .kpis {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .split {
    grid-template-columns: 100%;
  }
  section {
    overflow: auto;
  }
  .heading {
    flex-wrap: wrap;
  }
}
.order-link {
  color: var(--hc-strong);
  font-variant-numeric: tabular-nums;
}
.order-link:hover {
  text-decoration: underline;
}
.stock-filter {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 14px;
}
.updated {
  margin-left: auto;
}
.heading .updated + button {
  margin-left: 0;
}
@media (max-width: 1100px) {
  .updated {
    display: none;
  }
  .heading .updated + button {
    margin-left: auto;
  }
}
</style>
