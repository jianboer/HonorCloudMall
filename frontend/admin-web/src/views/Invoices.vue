<template>
  <el-card v-loading="loading">
    <template #header>发票管理</template>
    <el-select v-model="status" clearable placeholder="状态" style="width:140px;margin-bottom:12px" @change="load">
      <el-option label="待开具" value="PENDING" />
      <el-option label="已开具" value="ISSUED" />
    </el-select>
    <el-table :data="rows" size="small">
      <el-table-column prop="orderNo" label="订单号" width="150" />
      <el-table-column prop="title" label="抬头" />
      <el-table-column prop="taxNo" label="税号" width="140" />
      <el-table-column prop="amount" label="金额" width="90" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button v-if="row.status === 'PENDING'" link type="primary" @click="issue(row.id)">开具</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const loading = ref(false)
const rows = ref([])
const status = ref('PENDING')

onMounted(load)

async function load() {
  loading.value = true
  try {
    rows.value = await http.get('/trade/admin/invoices', { params: { status: status.value || undefined } })
  } catch (e) {
    ElMessage.error(e.message)
  } finally { loading.value = false }
}

async function issue(id) {
  await http.post(`/trade/admin/invoices/${id}/issue`)
  ElMessage.success('已开具')
  load()
}
</script>