<template>
  <TradeList
    ref="list"
    title="售后管理"
    unit="件"
    :icon="PackageCheck"
    endpoint="/aftersale/admin/requests"
    initial="all"
    :states="states"
  >
    <el-table-column label="售后申请" min-width="175"
      ><template #default="{ row }"
        >{{ row.reason || '未填写原因'
        }}<small>申请编号 #{{ row.id }}</small></template
      ></el-table-column
    >
    <el-table-column label="退款金额" min-width="120" align="right"
      ><template #default="{ row }">{{
        row.refundAmount == null
          ? '—'
          : '¥' + Number(row.refundAmount).toFixed(2)
      }}</template></el-table-column
    >
    <el-table-column label="操作" width="175" align="right"
      ><template #default="{ row }">
        <template v-if="row.status === 'PENDING'">
          <el-button
            type="primary"
            plain
            size="small"
            :disabled="busy"
            @click="processRow(row, true)"
            >通过</el-button
          >
          <el-button
            type="danger"
            plain
            size="small"
            :disabled="busy"
            @click="processRow(row, false)"
            >拒绝</el-button
          >
        </template>
        <el-button
          v-else-if="row.status === 'APPROVED'"
          type="warning"
          plain
          size="small"
          :disabled="busy"
          @click="processRow(row)"
          >执行退款</el-button
        >
        <span v-else>—</span>
      </template></el-table-column
    >
  </TradeList>
</template>
<script setup>
import { ElButton, ElMessage, ElMessageBox, ElTableColumn } from 'element-plus'
import { ref } from 'vue'
import { PackageCheck } from '@lucide/vue'
import TradeList from './TradeList.vue'
import http from '../api'
const states = {
  all: '全部申请',
  PENDING: '待审核',
  APPROVED: '待退款',
  REJECTED: '已拒绝',
  REFUNDED: '已退款',
}
const list = ref(),
  busy = ref(false)
async function processRow(row, pass) {
  if (busy.value) return
  busy.value = true
  const path = '/aftersale/admin/' + row.id
  const info = '订单 ' + row.orderNo + ' · 售后 #' + row.id
  const confirm = {
    type: 'warning',
    cancelButtonText: '取消',
    closeOnClickModal: false,
  }
  try {
    if (row.status === 'PENDING' && typeof pass === 'boolean') {
      const action = pass ? '通过' : '拒绝'
      await ElMessageBox.confirm(
        info + '，确认' + action + '该申请？',
        '售后审核',
        { ...confirm, confirmButtonText: '确认' + action },
      )
      await http.post(path + '/approve?pass=' + pass)
      ElMessage.success('已' + action)
    } else if (row.status === 'APPROVED') {
      const { value } = await ElMessageBox.prompt(
        info + '。请输入退款金额（元），如含额外补偿请核对金额。',
        '售后退款',
        {
          inputValue: row.refundAmount == null ? '' : String(row.refundAmount),
          confirmButtonText: '下一步',
          cancelButtonText: '取消',
          inputValidator: (v) =>
            (/^\d+(\.\d{1,2})?$/.test(v) &&
              Number.isFinite(Number(v)) &&
              Number(v) > 0) ||
            '请输入大于零且最多两位小数的金额',
        },
      )
      await ElMessageBox.confirm(
        info + '，确认退款 ¥' + value + '？',
        '核对退款金额',
        { ...confirm, confirmButtonText: '确认退款' },
      )
      await http.post(path + '/refund?amount=' + value)
      ElMessage.success('已标记退款')
    }
    await list.value?.load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close')
      ElMessage.error(e.message || '操作失败')
  } finally {
    busy.value = false
  }
}
</script>
