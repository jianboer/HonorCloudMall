<template>
  <el-card v-loading="loading">
    <template #header>我的订单</template>
    <el-table :data="orders">
      <el-table-column prop="orderNo" label="订单号" />
      <el-table-column prop="payAmount" label="实付" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="售后" width="200">
        <template #default="{ row }">
          <el-button size="small" @click="afterSale(row.orderNo)">申请售后</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const orders = ref([])

onMounted(async () => {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  loading.value = true
  try {
    orders.value = await http.get('/trade/orders')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
})

async function afterSale(orderNo) {
  try {
    const { value } = await ElMessageBox.prompt('请输入售后原因', '售后申请')
    await http.post('/aftersale/requests', { orderNo, reason: value })
    ElMessage.success('售后申请已提交')
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '提交失败')
  }
}
</script>