<template>
  <el-card v-loading="loading">
    <template #header>我的订单</template>
    <el-table :data="orders">
      <el-table-column prop="orderNo" label="订单号" width="200" />
      <el-table-column prop="payAmount" label="实付" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="receiverAddress" label="收货地址" show-overflow-tooltip />
      <el-table-column label="操作" width="280">
        <template #default="{ row }">
          <el-button v-if="row.status === 'CREATED'" size="small" @click="cancel(row.id)">取消</el-button>
          <el-button v-if="row.status === 'SHIPPED'" size="small" type="success" @click="confirm(row.id)">确认收货</el-button>
          <el-button size="small" @click="afterSale(row.orderNo)">售后</el-button>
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

onMounted(load)

async function load() {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  loading.value = true
  try {
    orders.value = await http.get('/trade/orders')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function cancel(id) {
  await http.post(`/trade/orders/${id}/cancel`)
  ElMessage.success('已取消')
  load()
}

async function confirm(id) {
  await http.post(`/trade/orders/${id}/confirm`)
  ElMessage.success('已确认收货')
  load()
}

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