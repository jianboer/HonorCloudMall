<template>
  <el-card v-loading="loading">
    <template #header>购物车</template>
    <el-table :data="rows">
      <el-table-column prop="productName" label="商品" />
      <el-table-column prop="skuName" label="规格" />
      <el-table-column prop="price" label="单价" />
      <el-table-column prop="quantity" label="数量" />
    </el-table>
    <div class="actions">
      <el-select v-model="addressId" placeholder="选择收货地址" style="width:220px;margin-right:12px" clearable>
        <el-option v-for="a in addresses" :key="a.id" :label="a.receiverName + ' ' + a.detail" :value="a.id" />
      </el-select>
      <el-input v-model="coupon" placeholder="优惠券码 HONOR10" style="width:180px;margin-right:12px" />
      <el-input v-model="remark" placeholder="订单备注" style="width:180px;margin-right:12px" />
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
const addresses = ref([])
const addressId = ref(null)
const coupon = ref('')
const remark = ref('')

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  loading.value = true
  try {
    rows.value = await http.get('/trade/cart/details')
    addresses.value = await http.get('/users/addresses')
    const def = addresses.value.find((a) => a.isDefault === 1)
    if (def) addressId.value = def.id
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
})

async function checkout() {
  try {
    const body = { couponCode: coupon.value || null, addressId: addressId.value, remark: remark.value || null }
    const order = await http.post('/trade/orders', body)
    await http.post(`/trade/orders/${order.order.id}/pay`)
    ElMessage.success(`支付成功：${order.order.orderNo}`)
    router.push('/orders')
  } catch (e) {
    ElMessage.error(e.message)
  }
}
</script>

<style scoped>
.actions { margin-top: 16px; display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
</style>