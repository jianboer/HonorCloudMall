<template>
  <div class="service-area">
    <ServiceHeader
      title="我的售后"
      subtitle="查询退款申请、审核结果与退货地址"
    />
    <section v-loading="loading" class="service-panel">
      <div class="service-tools">
        <el-radio-group v-model="filter"
          ><el-radio-button
            v-for="(label, key) in filters"
            :key="key"
            :value="key"
            >{{ label }} ·
            {{ list.filter((r) => matches(r, key)).length }}</el-radio-button
          ></el-radio-group
        ><el-button type="primary" @click="router.push('/orders')"
          >去订单申请售后</el-button
        >
      </div>
      <el-alert
        v-if="returnAddress"
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 12px"
        :title="'平台退货地址：' + returnAddress"
      />

      <el-table
        :data="list.filter((r) => matches(r, filter))"
        empty-text="暂无符合条件的售后申请"
      >
        <el-table-column prop="orderNo" label="订单号" />
        <el-table-column prop="reason" label="原因" show-overflow-tooltip />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" effect="light" round>{{
              statusLabel(row.status)
            }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column
          label="类型"
          width="98"
          :formatter="
            (r) =>
              ({ FULL: '全额退款', PARTIAL: '部分退款' })[r.refundType] ||
              r.refundType
          "
        />
        <el-table-column
          :formatter="
            (r) =>
              r.refundAmount == null
                ? '—'
                : '¥' + Number(r.refundAmount).toFixed(2)
          "
          label="退款额"
          width="90"
        />
        <el-table-column
          :formatter="(r) => dateText(r.createdAt)"
          label="申请时间"
          width="170"
        />
        <el-table-column label="进度" width="100">
          <template #default="{ row }">
            <el-button
              size="small"
              link
              type="primary"
              @click="openTimeline(row)"
              >查看进度</el-button
            >
          </template>
        </el-table-column>
      </el-table>

      <el-dialog v-model="dlg" title="售后进度" width="560px" align-center>
        <p class="service-summary">订单号 {{ activeRow?.orderNo }}</p>
        <div v-if="activeRow" class="pipe">
          <div
            v-for="(node, idx) in progressNodes"
            :key="node.key"
            class="pipe-node"
            :class="{
              done: node.done,
              current: node.current,
              reject: node.reject,
              pending: !node.done && !node.current && !node.reject,
            }"
          >
            <div class="pipe-dot">
              {{ node.reject ? '×' : node.done ? '✓' : idx + 1 }}
            </div>
            <div class="pipe-label">{{ node.label }}</div>
            <div
              v-if="idx < progressNodes.length - 1"
              class="pipe-line"
              :class="{ on: node.done }"
            />
          </div>
        </div>
        <p class="pipe-summary">{{ progressSummary }}</p>
        <el-divider />
        <el-timeline v-if="timeline.length">
          <el-timeline-item
            v-for="(t, i) in timeline"
            :key="i"
            :timestamp="dateText(t.createdAt)"
            :type="timelineType(t.status)"
            :hollow="i !== 0"
          >
            <strong>{{ statusLabel(t.status) }}</strong>
            <span v-if="t.note" class="tl-note"> — {{ t.note }}</span>
          </el-timeline-item>
        </el-timeline>
        <p v-else class="hint">暂无进度记录</p>
        <el-alert
          v-if="activeRow?.status === 'APPROVED'"
          type="warning"
          :closable="false"
          show-icon
          style="margin-top: 12px"
          :title="
            returnAddress
              ? `请寄回：${returnAddress}`
              : '审核已通过，请按平台指引寄回商品'
          "
        />
      </el-dialog>
    </section>
  </div>
</template>

<script setup>
import ServiceHeader from '../components/ServiceHeader.vue'
import { dateText } from '../utils/orders'
const filter = ref('all')
const filters = { all: '全部', active: '处理中', closed: '已结束' }
function matches(row, key) {
  return (
    key === 'all' ||
    (key === 'closed') === ['REFUNDED', 'REJECTED'].includes(row.status)
  )
}
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api'

const STEPS = [
  { key: 'PENDING', label: '已申请' },
  { key: 'APPROVED', label: '审核通过' },
  { key: 'RETURNING', label: '寄回中' },
  { key: 'REFUNDED', label: '已退款' },
]

const router = useRouter()
const loading = ref(false)
const list = ref([])
const dlg = ref(false)
const timeline = ref([])
const returnAddress = ref('')
const activeRow = ref(null)

const progressNodes = computed(() => {
  const status = activeRow.value?.status || 'PENDING'
  if (status === 'REJECTED') {
    return [
      {
        key: 'PENDING',
        label: '已申请',
        done: true,
        current: false,
        reject: false,
      },
      {
        key: 'REJECTED',
        label: '已拒绝',
        done: false,
        current: true,
        reject: true,
      },
    ]
  }
  const visualIdx = STEPS.findIndex((step) => step.key === status)
  return STEPS.map((s, i) => ({
    ...s,
    done: i < visualIdx || (status === 'REFUNDED' && i <= 3),
    current: status === 'REFUNDED' ? i === 3 : i === visualIdx,
    reject: false,
  }))
})

const progressSummary = computed(() => {
  const s = activeRow.value?.status
  if (s === 'PENDING') return '售后申请已提交，等待平台审核。'
  if (s === 'APPROVED')
    return '审核已通过：请尽快寄回商品，寄出后进度会进入质检/退款。'
  if (s === 'REJECTED') return '售后未通过，可查看时间轴备注或联系客服。'
  if (s === 'REFUNDED') return '退款已完成，金额将原路退回。'
  return '查看下方时间轴了解每一步处理记录。'
})

onMounted(async () => {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  try {
    returnAddress.value = await http.get('/trade/settings/return-address')
  } catch {
    /* ignore */
  }
  loading.value = true
  try {
    list.value = await http.get('/aftersale/requests')
  } finally {
    loading.value = false
  }
})

function statusLabel(status) {
  return (
    {
      PENDING: '待审核',
      APPROVED: '已通过',
      REJECTED: '已拒绝',
      REFUNDED: '已退款',
      RETURNING: '寄回中',
    }[status] || status
  )
}

function statusTag(status) {
  return (
    {
      PENDING: 'warning',
      APPROVED: 'success',
      REJECTED: 'danger',
      REFUNDED: 'info',
      RETURNING: 'primary',
    }[status] || 'info'
  )
}

function timelineType(status) {
  if (status === 'REJECTED') return 'danger'
  if (status === 'REFUNDED') return 'success'
  if (status === 'APPROVED') return 'primary'
  return 'warning'
}

async function openTimeline(row) {
  activeRow.value = row
  const records = await http.get(`/aftersale/requests/${row.id}/timeline`)
  if (activeRow.value.id !== row.id) return
  timeline.value = records || []
  dlg.value = true
}
</script>

<style scoped>
.pipe {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 4px;
  margin-bottom: 12px;
}
.pipe-node {
  flex: 1;
  position: relative;
  text-align: center;
  min-width: 0;
}
.pipe-dot {
  width: 28px;
  height: 28px;
  margin: 0 auto 6px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  background: #e2e8f0;
  color: #64748b;
}
.pipe-node.done .pipe-dot,
.pipe-node.current .pipe-dot {
  background: #16a34a;
  color: #fff;
}
.pipe-node.current .pipe-dot {
  box-shadow: 0 0 0 4px #bbf7d0;
}
.pipe-node.reject .pipe-dot {
  background: #dc2626;
  color: #fff;
  box-shadow: 0 0 0 4px #fecaca;
}
.pipe-label {
  font-size: 12px;
  color: #64748b;
  line-height: 1.3;
}
.pipe-node.done .pipe-label,
.pipe-node.current .pipe-label {
  color: #166534;
  font-weight: 600;
}
.pipe-node.reject .pipe-label {
  color: #b91c1c;
  font-weight: 600;
}
.pipe-line {
  position: absolute;
  top: 14px;
  left: calc(50% + 16px);
  width: calc(100% - 32px);
  height: 2px;
  background: #e2e8f0;
}
.pipe-line.on {
  background: #86efac;
}
.pipe-summary {
  margin: 0;
  font-size: 13px;
  color: var(--hc-muted, #64748b);
}
.tl-note {
  font-weight: 400;
  color: #64748b;
}
.hint {
  color: #94a3b8;
  font-size: 13px;
}
</style>
