<template>
  <el-card v-loading="loading">
    <template #header>优惠券</template>
    <h4>可领取</h4>
    <el-table :data="available" size="small" style="margin-bottom:20px">
      <el-table-column prop="code" label="券码" width="120" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="discountAmount" label="面额" width="80" />
      <el-table-column prop="minAmount" label="门槛" width="80" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="claim(row.code)">领取</el-button>
        </template>
      </el-table-column>
    </el-table>
    <h4>我的优惠券</h4>
    <el-table :data="mine" size="small">
      <el-table-column prop="code" label="券码" width="120" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="discountAmount" label="面额" width="80" />
      <el-table-column prop="minAmount" label="门槛" width="80" />
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const available = ref([])
const mine = ref([])

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  await reload()
})

async function reload() {
  loading.value = true
  try {
    available.value = await http.get('/promotions/coupons')
    mine.value = await http.get('/promotions/coupons/mine')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function claim(code) {
  await http.post(`/promotions/coupons/${code}/claim`)
  ElMessage.success('领取成功')
  reload()
}
</script>