<template>
  <TradeList
    ref="list"
    title="订单管理"
    unit="笔"
    :icon="Truck"
    endpoint="/trade/admin/orders"
    initial="PAID"
    :states="states"
  >
    <template #tools="{ status, total, disabled }">
      <el-button
        :icon="Download"
        :disabled="disabled || !total"
        :loading="exporting"
        @click="exportCsv(status)"
        >导出 CSV</el-button
      >
    </template>
    <el-table-column label="支付金额 / 运费" min-width="135" align="right"
      ><template #default="{ row }"
        ><strong>{{ money(row.payAmount) }}</strong
        ><small>运费 {{ money(row.shippingFee) }}</small></template
      ></el-table-column
    >
    <el-table-column prop="pointsUsed" label="积分" width="78" align="right" />
    <el-table-column label="支付截止" min-width="158"
      ><template #default="{ row }">{{
        row.expireAt?.replace('T', ' ').slice(0, 19) || '—'
      }}</template></el-table-column
    >
    <el-table-column label="物流" min-width="150" align="right"
      ><template #default="{ row }">
        <el-button
          v-if="row.status === 'PAID'"
          type="primary"
          plain
          size="small"
          :icon="Truck"
          @click="open(row)"
          >发货</el-button
        >
        <template v-else
          >{{ row.shippingCompany || '—'
          }}<small>{{ row.trackingNo }}</small></template
        >
      </template></el-table-column
    >
  </TradeList>
  <el-drawer
    :model-value="!!order"
    @close="order = null"
    title="订单发货"
    size="min(430px,100vw)"
    :close-on-click-modal="false"
    :close-on-press-escape="!busy"
    :show-close="!busy"
  >
    <template v-if="order">
      <el-alert
        :title="'订单号 ' + order.orderNo"
        :closable="false"
        type="info"
      />
      <el-form
        label-position="top"
        :disabled="busy"
        @submit.prevent="ship"
        style="margin-top: 20px"
      >
        <el-form-item label="快递公司" required
          ><el-input v-model.trim="form.company" placeholder="输入快递公司"
        /></el-form-item>
        <el-form-item label="快递单号" required
          ><el-input v-model.trim="form.tracking" placeholder="输入快递单号"
        /></el-form-item>
        <el-button @click="order = null">取消</el-button>
        <el-button native-type="submit" type="primary" :loading="busy"
          >确认发货</el-button
        >
      </el-form></template
    >
  </el-drawer>
</template>
<script setup>
import {
  ElAlert,
  ElButton,
  ElDrawer,
  ElForm,
  ElFormItem,
  ElInput,
  ElMessage,
  ElMessageBox,
  ElTableColumn,
} from 'element-plus'
import { ref, reactive } from 'vue'
import { Truck, Download } from '@lucide/vue'
import http, { newIdempotentKey } from '../api'
import TradeList from './TradeList.vue'
const states = {
  all: '全部订单',
  CREATED: '待支付',
  PAID: '待发货',
  SHIPPED: '已发货',
  COMPLETED: '已完成',
  CANCELLED: '已取消',
  REFUNDING: '退款中',
  REFUNDED: '已退款',
}
const money = (v) => (v == null ? '—' : '¥' + Number(v).toFixed(2))
const list = ref(),
  order = ref(null),
  form = reactive({ company: '', tracking: '' }),
  busy = ref(false),
  exporting = ref(false)
function open(row) {
  order.value = row
  form.company = ''
  form.tracking = ''
}
async function ship() {
  if (busy.value || !order.value) return
  if (!form.company || !form.tracking)
    return ElMessage.warning('请填写快递公司和快递单号')
  busy.value = true
  try {
    await http.post(
      '/trade/admin/orders/' + order.value.id + '/ship',
      { shippingCompany: form.company, trackingNo: form.tracking },
      { headers: { 'X-Idempotent-Key': newIdempotentKey() } },
    )
    order.value = null
    ElMessage.success('已发货')
    await list.value?.load()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    busy.value = false
  }
}
async function exportCsv(status) {
  if (exporting.value) return
  exporting.value = true
  try {
    await ElMessageBox.confirm(
      '导出「' +
        states[status] +
        '」下的订单，最多 2000 笔。本页搜索不影响导出范围。',
      '导出订单',
      { confirmButtonText: '确认导出', cancelButtonText: '取消' },
    )
    const token = localStorage.getItem('admin_token')
    const qs = new URLSearchParams({ limit: '2000' })
    if (status !== 'all') qs.set('status', status)
    const res = await fetch('/api/trade/admin/orders/export?' + qs, {
      headers: token ? { Authorization: 'Bearer ' + token } : {},
    })
    if (!res.ok || !res.headers.get('content-type')?.includes('text/csv'))
      throw Error('导出失败，请刷新后重试')
    const url = URL.createObjectURL(await res.blob())
    const a = document.createElement('a')
    a.href = url
    a.download = 'orders-' + status + '.csv'
    a.click()
    setTimeout(() => URL.revokeObjectURL(url), 1000)
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message)
  } finally {
    exporting.value = false
  }
}
</script>
