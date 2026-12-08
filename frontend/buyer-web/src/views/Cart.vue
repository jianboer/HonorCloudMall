<template>
  <el-card v-loading="loading">
    <template #header>购物车</template>
    <el-table :data="rows">
      <el-table-column prop="skuId" label="SKU" />
      <el-table-column prop="quantity" label="数量" />
    </el-table>
    <div class="actions">
      <el-input v-model="coupon" placeholder="优惠券码，如 HONOR10" style="width: 220px; margin-right: 12px" />
      <el-button type="primary" @click="checkout">结算下单</el-button>
    </div>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const rows = ref([])
const coupon = ref('')

onMounted(async () => {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  loading.value = true
  try {
    rows.value = await http.get('/trade/cart')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
})

async function checkout() {
  try {
    const order = await http.post('/trade/orders', coupon.value ? { couponCode: coupon.value } : {})
    await http.post(`/trade/orders/${order.order.id}/pay`)
    ElMessage.success(`支付成功：${order.order.orderNo}`)
    router.push('/orders')
  } catch (e) {
    ElMessage.error(e.message)
  }
}
</script>

<style scoped>
.actions { margin-top: 16px; display: flex; align-items: center; }
</style>