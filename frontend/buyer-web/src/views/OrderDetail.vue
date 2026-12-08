<template>
  <el-card v-loading="loading">
    <template v-if="detail">
      <h3>订单 {{ detail.order.orderNo }}</h3>
      <p>状态：{{ detail.order.status }} · 实付 ¥{{ detail.order.payAmount }}</p>
      <p v-if="detail.order.invoiceTitle">发票：{{ detail.order.invoiceTitle }} {{ detail.order.invoiceTaxNo }}</p>
      <el-table :data="detail.items">
        <el-table-column prop="productName" label="商品" />
        <el-table-column prop="skuName" label="规格" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="price" label="单价" width="90" />
      </el-table>
      <div v-if="detail.order.status === 'CREATED'" class="actions">
        <el-radio-group v-model="payChannel">
          <el-radio value="MOCK">模拟支付</el-radio>
          <el-radio value="WALLET">余额支付</el-radio>
        </el-radio-group>
        <el-button type="primary" @click="pay">去支付</el-button>
      </div>
    </template>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { newIdempotentKey } from '../api'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const detail = ref(null)
const payChannel = ref('MOCK')

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  loading.value = true
  try {
    detail.value = await http.get(`/trade/orders/${route.params.id}`)
  } finally { loading.value = false }
})

async function pay() {
  await http.post(`/trade/orders/${route.params.id}/pay?payChannel=${payChannel.value}`, null, {
    headers: { 'X-Idempotent-Key': newIdempotentKey() }
  })
  ElMessage.success('支付成功')
  router.push('/orders')
}
</script>

<style scoped>
.actions { margin-top: 16px; display: flex; gap: 12px; align-items: center; }
</style>