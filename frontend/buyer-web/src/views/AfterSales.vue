<template>
  <el-card v-loading="loading">
    <template #header>我的售后</template>
    <el-table :data="list">
      <el-table-column prop="orderNo" label="订单号" />
      <el-table-column prop="reason" label="原因" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column prop="refundType" label="类型" width="90" />
      <el-table-column prop="refundAmount" label="退款额" width="90" />
      <el-table-column prop="createdAt" label="申请时间" width="170" />
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const list = ref([])

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  loading.value = true
  try {
    list.value = await http.get('/aftersale/requests')
  } finally { loading.value = false }
})
</script>