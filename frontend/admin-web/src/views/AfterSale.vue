<template>
  <el-card v-loading="loading">
    <el-checkbox v-model="pending" @change="() => { page = 1; load() }">只看待审核</el-checkbox><el-table :data="list">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="orderNo" label="订单号" />
      <el-table-column prop="reason" label="原因" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button size="small" @click="approve(row.id, true)">通过</el-button>
          <el-button size="small" @click="approve(row.id, false)">拒绝</el-button>
          <el-button v-if="row.status === 'APPROVED'" size="small" type="warning" @click="refund(row)">执行退款</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-model:current-page="page"
      :page-size="size"
      :total="total"
      layout="total, prev, pager, next"
      style="margin-top:12px"
      @current-change="load"
    />
  </el-card>
</template>

<script setup>
import { useRoute } from 'vue-router'
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api'

const pending = ref(useRoute().query.status === 'PENDING')
const loading = ref(false)
const list = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

onMounted(load)

async function load() {
  loading.value = true
  try {
    const res = await http.get('/aftersale/admin/requests', { params: { status: pending.value ? 'PENDING' : undefined, page: page.value, size: size.value } })
    list.value = res.records || []
    total.value = res.total || 0
  } finally { loading.value = false }
}

async function approve(id, pass) {
  await http.post(`/aftersale/admin/${id}/approve?pass=${pass}`)
  ElMessage.success('已处理')
  load()
}

async function refund(row) {
  const suggested = row.refundAmount != null ? String(row.refundAmount) : '10'
  const { value } = await ElMessageBox.prompt(
    '退款金额（部分退款可超过商品原价/实付，用于补偿）',
    '售后退款',
    {
      inputValue: suggested,
      inputPattern: /^\d+(\.\d{1,2})?$/,
      inputErrorMessage: '请输入有效金额'
    }
  )
  await http.post(`/aftersale/admin/${row.id}/refund?amount=${value}`)
  ElMessage.success('已标记退款')
  load()
}
</script>