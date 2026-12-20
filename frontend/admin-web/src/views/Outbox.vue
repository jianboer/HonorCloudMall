<template>
  <section>
    <header class="page-bar">
      <div>
        <h1 class="page-title">异常任务</h1>
        <div class="hint">
          查看消息投递和支付后补偿任务，核对失败原因后再重试。
        </div>
      </div>
      <el-button
        :icon="RefreshCw"
        :loading="loading"
        :disabled="busy"
        @click="load"
        >刷新</el-button
      >
    </header>
    <el-alert
      v-if="statsError"
      type="warning"
      :closable="false"
      title="队列统计加载失败，请刷新重试。"
    />
    <div class="metrics">
      <div
        v-for="m in metrics"
        :key="m.key"
        :class="{ danger: m.dead && stats?.[m.key] > 0 }"
      >
        <i><component :is="m.icon" :size="20" /></i>
        <div>
          {{ m.name }}<b>{{ stats?.[m.key] ?? '—' }}</b>
        </div>
      </div>
    </div>
    <el-card>
      <el-tabs
        :model-value="tab"
        :before-leave="() => !busy"
        @tab-change="switchTab"
      >
        <el-tab-pane label="Outbox 消息" name="outbox" />
        <el-tab-pane label="支付后补偿" name="paypost" />
      </el-tabs>
      <div class="tools">
        <el-input
          v-model="keyword"
          :prefix-icon="Search"
          clearable
          :placeholder="
            isPay ? '搜索订单 ID、类型或错误' : '搜索编号、路由键或错误'
          "
          aria-label="搜索任务"
        />
        <el-select
          v-model="status"
          placeholder="全部状态"
          aria-label="任务状态"
        >
          <el-option label="全部状态" value="" />
          <el-option :label="pendingLabel" value="PENDING" />
          <el-option label="死信" value="DEAD" />
        </el-select>
        <el-button @click="reset">重置</el-button>
        <el-button
          type="warning"
          plain
          :icon="RotateCcw"
          :disabled="busy || loading || !!error || !hasDead"
          @click="retry(null)"
          >批量重试死信</el-button
        >
      </div>
      <div class="caption">
        <ListChecks :size="18" />任务列表<el-tag v-if="!loading && !error"
          >{{ filtered.length }} 条</el-tag
        ><span class="hint">列表限最近 100 条，批量重试不受筛选限制</span>
      </div>
      <p class="hint" v-if="isPay">
        销量、积分、发票登记或优惠券核销失败时进入补偿队列，系统最多自动重试 5
        次。
      </p>
      <el-result
        v-if="error"
        icon="warning"
        title="任务列表加载失败"
        :sub-title="error"
        ><template #extra
          ><el-button @click="load">重新加载</el-button></template
        ></el-result
      >
      <el-table
        v-else
        :key="tab"
        v-loading="loading"
        :data="visible"
        row-key="id"
      >
        <template #empty
          ><el-empty
            :image-size="80"
            :description="rows.length ? '没有匹配的任务' : '当前队列暂无任务'"
            ><el-button v-if="rows.length" @click="reset"
              >清空筛选</el-button
            ></el-empty
          ></template
        >
        <el-table-column
          :label="isPay ? '补偿类型 / 订单' : '路由键 / 消息编号'"
          min-width="180"
        >
          <template #default="{ row }"
            ><strong>{{
              isPay ? taskNames[row.taskType] || row.taskType : row.topic
            }}</strong
            ><small>{{
              isPay
                ? '订单 #' + row.orderId + ' · 任务 #' + row.id
                : '#' + row.id
            }}</small></template
          ></el-table-column
        >
        <el-table-column v-if="isPay" label="补偿内容" min-width="146"
          ><template #default="{ row }">{{
            description(row)
          }}</template></el-table-column
        >
        <el-table-column label="状态" width="98"
          ><template #default="{ row }"
            ><el-tag :type="row.status === 'DEAD' ? 'danger' : 'warning'">{{
              label(row)
            }}</el-tag></template
          ></el-table-column
        >
        <el-table-column
          label="重试次数"
          prop="retryCount"
          width="90"
          align="center"
        />
        <el-table-column label="最近错误" min-width="160" show-overflow-tooltip
          ><template #default="{ row }">{{
            row.lastError || '—'
          }}</template></el-table-column
        >
        <el-table-column label="操作" width="135" align="right">
          <template #default="{ row }"
            ><el-button link type="primary" @click="selected = row"
              >详情</el-button
            >
            <el-button
              link
              type="primary"
              :disabled="busy || loading"
              @click="retry(row)"
              >{{ isPay ? '重试' : '重发' }}</el-button
            ></template
          >
        </el-table-column>
      </el-table>
      <el-pagination
        v-if="!error && filtered.length > size"
        v-model:current-page="page"
        background
        layout="prev,pager,next"
        :page-size="size"
        :total="filtered.length"
      />
    </el-card>
    <el-drawer
      :model-value="!!selected"
      @close="selected = null"
      size="min(490px,100vw)"
      :title="isPay ? '补偿任务详情' : 'Outbox 消息详情'"
      :show-close="!busy"
      :close-on-click-modal="!busy"
      :close-on-press-escape="!busy"
    >
      <template v-if="selected">
        <div class="record-head">
          <ListChecks :size="19" /><strong>#{{ selected.id }}</strong
          >{{ label(selected) }}
        </div>
        <dl>
          <template v-if="isPay"
            ><dt>订单 ID</dt>
            <dd>{{ selected.orderId }}</dd>
            <dt>任务类型</dt>
            <dd>{{ selected.taskType }}</dd>
            <dt>补偿内容</dt>
            <dd>{{ description(selected) }}</dd></template
          >
          <template v-else
            ><dt>路由键</dt>
            <dd>{{ selected.topic }}</dd></template
          >
          <dt>创建时间</dt>
          <dd>{{ date(selected.createdAt) }}</dd>
          <template v-if="selected.updatedAt"
            ><dt>更新时间</dt>
            <dd>{{ date(selected.updatedAt) }}</dd></template
          >
          <dt>重试次数</dt>
          <dd>{{ selected.retryCount }}</dd>
        </dl>
        <h3>最近错误</h3>
        <pre>{{ selected.lastError || '暂无错误信息' }}</pre>
        <template v-if="!isPay"
          ><h3>消息载荷</h3>
          <pre>{{ selected.payload || '—' }}</pre>
        </template>
      </template>
      <template #footer
        ><el-button :disabled="busy" @click="selected = null">返回</el-button
        ><el-button
          v-if="selected"
          type="primary"
          :loading="busy"
          @click="retry(selected)"
          >{{ isPay ? '重试任务' : '重发消息' }}</el-button
        ></template
      >
    </el-drawer>
  </section>
</template>
<script setup>
import {
  ElAlert,
  ElButton,
  ElCard,
  ElDrawer,
  ElEmpty,
  ElInput,
  ElMessage,
  ElMessageBox,
  ElOption,
  ElPagination,
  ElResult,
  ElSelect,
  ElTable,
  ElTableColumn,
  ElTabPane,
  ElTabs,
  ElTag,
} from 'element-plus'
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import {
  RefreshCw,
  RotateCcw,
  Search,
  ListChecks,
  Mail,
  MailWarning,
  Clock,
  TriangleAlert,
} from '@lucide/vue'
import http from '../api'
const metrics = [
  { key: 'outboxPending', name: '消息待发送', icon: Mail },
  { key: 'outboxDead', name: '消息死信', icon: MailWarning, dead: true },
  { key: 'payPostPending', name: '补偿待处理', icon: Clock },
  { key: 'payPostDead', name: '补偿死信', icon: TriangleAlert, dead: true },
]
const taskNames = {
  SALES_BUMP: '销量更新',
  POINTS_EARN: '积分发放',
  COUPON_MARK: '优惠券核销',
  INVOICE_PENDING: '发票登记',
}
const route = useRoute()
const tab = ref('outbox'),
  isPay = computed(() => tab.value === 'paypost')
const pendingLabel = computed(() => (isPay.value ? '待处理' : '待发送'))
const path = computed(
  () => '/trade/admin/' + (isPay.value ? 'pay-post-tasks' : 'outbox'),
)
const stats = ref(null),
  statsError = ref(false),
  rows = ref([]),
  loading = ref(false),
  error = ref(''),
  busy = ref(false),
  selected = ref(null)
const status = ref(''),
  keyword = ref(''),
  page = ref(1),
  size = 10
const date = (v) => (v ? String(v).replace('T', ' ').slice(0, 19) : '—')
const label = (row) =>
  row.status === 'DEAD'
    ? '死信'
    : row.status === 'PENDING'
      ? pendingLabel.value
      : row.status
function description(r) {
  switch (r.taskType) {
    case 'SALES_BUMP':
      return 'SKU ' + r.skuId + ' × ' + r.quantity
    case 'POINTS_EARN':
      return '用户 ' + r.userId + ' · ' + r.pointsDelta + ' 积分'
    case 'COUPON_MARK':
      return '券 ' + r.refNo + ' · 用户 ' + r.userId
    case 'INVOICE_PENDING':
      return '订单 ' + r.orderId + ' 待开票登记'
    default:
      return '—'
  }
}
const filtered = computed(() => {
  const q = keyword.value.trim().toLowerCase()
  return rows.value.filter(
    (r) =>
      (!status.value || r.status === status.value) &&
      [
        '#' + r.id,
        r.orderId,
        r.topic,
        r.taskType,
        taskNames[r.taskType],
        r.lastError,
        description(r),
      ]
        .join(' ')
        .toLowerCase()
        .includes(q),
  )
})
const visible = computed(() =>
  filtered.value.slice((page.value - 1) * size, page.value * size),
)
const hasDead = computed(
  () =>
    stats.value?.[isPay.value ? 'payPostDead' : 'outboxDead'] > 0 ||
    rows.value.some((r) => r.status === 'DEAD'),
)
watch([status, keyword], () => (page.value = 1))
function reset() {
  keyword.value = ''
  status.value = ''
  page.value = 1
}
function switchTab(key) {
  if (tab.value === key) return
  tab.value = key
  selected.value = null
  rows.value = []
  reset()
  load()
}
let seq = 0
watch(
  () => route.query.tab,
  (key) => {
    const next = key === 'paypost' ? 'paypost' : 'outbox'
    if (next !== tab.value) switchTab(next)
    else load()
  },
  { immediate: true },
)
async function load() {
  const id = ++seq
  loading.value = true
  error.value = ''
  statsError.value = false
  const [count, list] = await Promise.allSettled([
    http.get('/trade/admin/robustness-stats'),
    http.get(path.value),
  ])
  if (id !== seq) return
  statsError.value = count.status === 'rejected'
  stats.value = count.value ?? null
  if (list.status === 'rejected')
    error.value = list.reason?.message || '请稍后再试'
  rows.value = list.value || []
  page.value = Math.min(
    page.value,
    Math.max(1, Math.ceil(filtered.value.length / size)),
  )
  loading.value = false
}
async function retry(row) {
  if (busy.value || loading.value || (!row && !hasDead.value)) return
  const pay = isPay.value,
    endpoint = path.value
  const queue = pay ? '支付后补偿' : 'Outbox 消息'
  const action = row ? (pay ? '重试任务' : '重发消息') : '批量重试死信'
  const message = row
    ? pay
      ? '立即重试订单 #' +
        row.orderId +
        ' 的补偿任务 #' +
        row.id +
        '（' +
        description(row) +
        '）？'
      : '将消息 #' +
        row.id +
        '（' +
        row.topic +
        '）的重试次数清零并重新排队发送？'
    : '将「' +
      queue +
      '」队列中死信按编号从小到大重新排队，最多处理 200 条并清零重试次数。当前页和搜索筛选不限制处理范围。'
  busy.value = true
  try {
    await ElMessageBox.confirm(message, action, {
      type: 'warning',
      confirmButtonText: '确认' + action,
      cancelButtonText: '取消',
      closeOnClickModal: false,
    })
    const suffix = row
      ? '/' + row.id + (pay ? '/retry' : '/resend')
      : '/retry-dead'
    const count = await http.post(endpoint + suffix)
    selected.value = null
    ElMessage.success(
      row
        ? pay
          ? '已触发补偿重试'
          : '消息已重新排队'
        : '已重新排队 ' + count + ' 条死信',
    )
    await load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close')
      ElMessage.error(e.message || '请求失败，请刷新核对任务状态')
  } finally {
    busy.value = false
  }
}
</script>
<style scoped src="../styles/system.css"></style>
<style scoped>
.metrics {
  margin-bottom: 18px;
}
.metrics > div {
  display: flex;
  align-items: center;
  gap: 14px;
  flex: 1 1 145px;
  padding: 16px;
  background: var(--hc-surface);
  border: 1px solid var(--hc-line);
  border-radius: var(--hc-radius);
  box-shadow: var(--hc-shadow);
  font-size: 13px;
  color: var(--hc-muted);
}
.metrics i {
  width: 40px;
  height: 40px;
  display: grid;
  place-items: center;
  border-radius: 12px;
  background: var(--hc-soft);
  color: var(--hc-primary);
}
.metrics b {
  display: block;
  font-size: 23px;
  color: var(--hc-text);
  margin-top: 4px;
}
.metrics .danger i {
  background: var(--el-color-danger-light-9);
  color: var(--el-color-danger);
}
.metrics .danger b {
  color: var(--el-color-danger);
}
@media (max-width: 1110px) {
  .metrics {
    display: grid;
    grid-template-columns: 1fr 1fr;
  }
}
</style>
