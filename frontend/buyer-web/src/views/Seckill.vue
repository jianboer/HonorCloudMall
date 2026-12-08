<template>
  <el-card v-loading="loading">
    <template #header>限时秒杀</template>
    <el-table :data="list">
      <el-table-column prop="title" label="活动" />
      <el-table-column prop="skuId" label="SKU" />
      <el-table-column prop="seckillPrice" label="秒杀价" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button size="small" type="danger" @click="claim(row.id)">抢购</el-button>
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
const list = ref([])

onMounted(async () => {
  loading.value = true
  try {
    list.value = await http.get('/promotions/seckill/ongoing')
  } finally { loading.value = false }
})

async function claim(id) {
  try {
    await http.post(`/promotions/seckill/${id}/claim`, null, { headers: { 'X-Idempotent-Key': newIdempotentKey() } })
    ElMessage.success('抢购成功，请尽快下单')
  } catch (e) { ElMessage.error(e.message) }
}
</script>