<template>
  <el-config-provider :locale="zhCn"
    ><div class="orders">
      <div class="heading">
        <h1>订单管理</h1>
        <el-button aria-label="刷新订单" :loading="loading" @click="load"
          ><RefreshCw :size="16"
        /></el-button>
        <el-button
          type="primary"
          :disabled="loading || !filtered.length || !!error"
          @click="download"
          ><Download :size="16" />导出当前结果</el-button
        >
      </div>
      <div class="states">
        <button
          v-for="[key, label, icon] in tabs"
          :key="key"
          :aria-pressed="status === key"
          @click="status = key"
        >
          <component :is="icon" :size="22" />{{ label
          }}<strong>{{
            loading || error
              ? '—'
              : orders.filter((o) => !key || o.status === key).length
          }}</strong>
        </button>
      </div>
      <section v-loading="loading">
        <div class="filters">
          <el-input
            v-model="query"
            placeholder="搜索订单编号"
            clearable
            aria-label="订单编号"
            ><template #prefix><Search :size="17" /></template
          ></el-input>
          <el-date-picker
            v-model="dates"
            type="daterange"
            value-format="YYYY-MM-DD"
            start-placeholder="下单开始日期"
            end-placeholder="结束日期"
            range-separator="至"
          />
          <el-button @click="reset">重置</el-button>
        </div>
        <el-empty v-if="error" :description="error"
          ><el-button @click="load">重试</el-button></el-empty
        >
        <el-empty
          v-else-if="!loading && !filtered.length"
          description="没有符合条件的订单"
          ><el-button @click="reset">查看全部订单</el-button></el-empty
        >
        <template v-else>
          <el-table :data="rows" row-key="id" empty-text="正在加载订单">
            <el-table-column label="订单编号 / 下单时间" min-width="210"
              ><template #default="{ row }">
                <button class="order-no" @click="open(row)">
                  {{ row.orderNo }}
                </button>
                <small>{{ time(row.createdAt) }}</small></template
              ></el-table-column
            >
            <el-table-column label="实付金额" min-width="115"
              ><template #default="{ row }"
                ><b>{{ money(row.payAmount) }}</b
                ><small>运费 {{ money(row.shippingFee) }}</small></template
              ></el-table-column
            >
            <el-table-column label="抵扣积分" width="90"
              ><template #default="{ row }">{{
                row.pointsUsed ?? '—'
              }}</template></el-table-column
            >
            <el-table-column label="订单状态" min-width="98"
              ><template #default="{ row }"
                ><el-tag round :type="tone(row.status)">{{
                  labelOf(row.status)
                }}</el-tag></template
              ></el-table-column
            >
            <el-table-column label="交付要求" min-width="110"
              ><template #default="{ row }"
                >{{ Number(row.giftMode) === 1 ? '礼盒配送' : '普通配送'
                }}<small>{{
                  row.preferredDeliveryDate || '未指定日期'
                }}</small></template
              ></el-table-column
            >
            <el-table-column label="操作" width="156" fixed="right"
              ><template #default="{ row }"
                ><el-button link type="primary" @click="open(row)"
                  >详情</el-button
                >
                <el-button
                  v-if="row.status === 'PAID' && !sent.has(row.id)"
                  size="small"
                  type="primary"
                  @click="open(row, true)"
                  >发货</el-button
                >
                <el-button v-else link @click="open(row)">{{
                  sent.has(row.id) ? '本店已发货' : '查看履约'
                }}</el-button></template
              ></el-table-column
            >
          </el-table>
          <footer>
            <span>共 {{ filtered.length }} 笔订单</span
            ><el-pagination
              v-model:current-page="page"
              v-model:page-size="size"
              :page-sizes="[10, 20, 50]"
              :total="filtered.length"
              layout="sizes, prev, pager, next"
              :pager-count="5"
            />
          </footer>
        </template>
      </section>
      <OrderFulfillment
        v-if="selected"
        :order="selected"
        :shipping="shipping"
        @close="selected = null"
        @sent="(id) => sent.add(id)"
        @refresh="load"
      /></div
  ></el-config-provider>
</template>
<script setup>
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'
import {
  ClipboardList,
  Truck,
  PackageCheck,
  CircleCheck,
  Download,
  RefreshCw,
  Search,
} from '@lucide/vue'
import http, { merchantShopParams } from '../api'
import OrderFulfillment from '../components/OrderFulfillment.vue'
import { labelOf, time, money } from '../orderDisplay'
const tabs = [
  ['', '全部订单', ClipboardList],
  ['PAID', '待发货', Truck],
  ['SHIPPED', '已发货', PackageCheck],
  ['COMPLETED', '已完成', CircleCheck],
]
const orders = ref([]),
  sent = ref(new Set()),
  status = ref('PAID'),
  query = ref(''),
  dates = ref(null),
  page = ref(1),
  size = ref(10)
const selected = ref(null),
  shipping = ref(false),
  loading = ref(false),
  error = ref('')
const tone = (s) =>
  ({
    PAID: 'warning',
    SHIPPED: 'primary',
    COMPLETED: 'success',
    REFUNDING: 'danger',
  })[s] || 'info'
const filtered = computed(() =>
  orders.value.filter((o) => {
    const day = o.createdAt?.slice(0, 10)
    return (
      (!status.value || status.value === o.status) &&
      String(o.orderNo)
        .toLowerCase()
        .includes(query.value.trim().toLowerCase()) &&
      (!dates.value?.length || (day >= dates.value[0] && day <= dates.value[1]))
    )
  }),
)
const rows = computed(() =>
  filtered.value.slice((page.value - 1) * size.value, page.value * size.value),
)
watch([status, query, dates, size], () => (page.value = 1))
function reset() {
  status.value = query.value = ''
  dates.value = null
  page.value = 1
}
function open(row, ship = false) {
  shipping.value = ship
  selected.value = row
}
const controller = new AbortController()
onBeforeUnmount(() => controller.abort())
onMounted(load)
async function load() {
  if (loading.value) return
  loading.value = true
  error.value = ''
  const result = new Map()
  try {
    for (let n = 1; ; n++) {
      const { records, total } = await http.get('/merchant/orders', {
        params: merchantShopParams({ page: n, size: 50 }),
        signal: controller.signal,
      })
      const before = result.size
      for (const o of records) result.set(o.id, o)
      if (result.size >= total || total == null) break
      if (result.size === before) throw Error('订单列表发生变化，请重新加载')
    }
    orders.value = [...result.values()]
    page.value = Math.min(
      page.value,
      Math.max(1, Math.ceil(filtered.value.length / size.value)),
    )
  } catch (e) {
    error.value = e.message || '订单加载失败'
  } finally {
    loading.value = false
  }
}
function csvCell(value) {
  const text = String(value ?? '').replace(/^\s*[=+@-]/, (match) => "'" + match)
  return '"' + text.replaceAll('"', '""') + '"'
}
function download() {
  const keys = ['orderNo', 'userId', 'status', 'payAmount', 'createdAt']
  const lines = [
    keys.join(','),
    ...filtered.value.map((o) => keys.map((k) => csvCell(o[k])).join(',')),
  ]
  const a = document.createElement('a')
  a.href = URL.createObjectURL(
    new Blob(['\uFEFF', lines.join('\r\n')], {
      type: 'text/csv;charset=utf-8',
    }),
  )
  a.download =
    'merchant-orders-' + new Date().toISOString().slice(0, 10) + '.csv'
  a.click()
  setTimeout(() => URL.revokeObjectURL(a.href), 1000)
}
</script>
<style scoped>
.heading,
.filters,
footer,
.states button {
  display: flex;
  align-items: center;
  gap: 12px;
}
h1 {
  font-size: 27px;
  margin: 0 auto 0 0;
}
.heading button {
  margin: 0;
  height: 38px;
}
.heading svg {
  margin-right: 4px;
}
.states {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  margin: 18px 0;
}
.states button,
section {
  background: var(--hc-surface);
  border: 1px solid var(--hc-line);
  border-radius: 14px;
  box-shadow: var(--hc-shadow);
  padding: 18px;
}
.states button,
.order-no {
  font: inherit;
  cursor: pointer;
  color: inherit;
}
.states button:hover {
  border-color: var(--hc-accent);
}
.states strong {
  margin-left: auto;
  font-size: 24px;
}
.states svg,
b {
  color: var(--hc-primary);
}
.states button[aria-pressed='true'] {
  background: linear-gradient(115deg, var(--hc-accent), var(--hc-primary));
  color: white;
}
.states button[aria-pressed='true'] svg {
  color: white;
}
.filters {
  margin-bottom: 16px;
}
.filters .el-input {
  max-width: 380px;
  flex: 1;
}
.filters :deep(.el-range-editor) {
  max-width: 350px;
}
.order-no {
  background: none;
  border: 0;
  padding: 0;
  text-align: left;
  font-weight: 600;
}
.order-no:hover {
  color: var(--hc-strong);
}
small {
  display: block;
  color: var(--hc-muted);
  margin-top: 3px;
  font-size: 13px;
}
footer {
  justify-content: space-between;
  margin-top: 20px;
  font-size: 14px;
  color: var(--hc-muted);
  flex-wrap: wrap;
}
@media (max-width: 1150px) {
  .states button,
  section {
    padding: 12px;
  }
  .states {
    gap: 8px;
  }
  .states button {
    gap: 6px;
  }
}
@media (max-width: 950px) {
  .states {
    grid-template-columns: 1fr 1fr;
  }
  .filters,
  .heading {
    flex-wrap: wrap;
  }
  .filters .el-input {
    min-width: 180px;
  }
}
</style>
