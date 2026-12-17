<template>
  <el-card v-loading="loading">
    <template #header>积分商城</template>
    <el-table :data="items">
      <el-table-column prop="title" label="兑换项" />
      <el-table-column prop="couponCode" label="券码" width="120" />
      <el-table-column prop="pointsCost" label="积分" width="90" />
      <el-table-column prop="stock" label="库存" width="80" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="redeem(row.id)">兑换</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http, { newIdempotentKey } from '../api'

const loading = ref(false)
const items = ref([])

onMounted(load)

async function load() {
  loading.value = true
  try {
    items.value = await http.get('/promotions/points-mall/items')
  } finally {
    loading.value = false
  }
}

async function redeem(id) {
  await http.post(`/promotions/points-mall/items/${id}/redeem`, null, {
    headers: { 'X-Idempotent-Key': newIdempotentKey() }
  })
  ElMessage.success('兑换成功，优惠券已发放')
  load()
}
</script>