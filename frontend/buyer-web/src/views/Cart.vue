<template>
  <el-card v-loading="loading">
    <template #header>购物车</template>
    <el-table :data="rows">
      <el-table-column prop="productName" label="商品" />
      <el-table-column prop="skuName" label="规格" />
      <el-table-column prop="price" label="单价" />
      <el-table-column prop="quantity" label="数量" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.valid ? 'success' : 'danger'">{{ row.valid ? '有效' : row.invalidReason }}</el-tag>
        </template>
      </el-table-column>
    </el-table>
    <div class="actions">
      <el-select v-model="addressId" placeholder="选择收货地址" style="width:220px;margin-right:12px" clearable>
        <el-option v-for="a in addresses" :key="a.id" :label="a.receiverName + ' ' + a.detail" :value="a.id" />
      </el-select>
      <el-input v-model="coupon" placeholder="优惠券码 HONOR10" style="width:180px;margin-right:12px" />
      <el-input v-model="remark" placeholder="订单备注" style="width:180px;margin-right:12px" />
      <el-input-number v-model="pointsToUse" :min="0" :step="100" placeholder="使用积分" />
      <el-input v-model="invoiceTitle" placeholder="发票抬头" style="width:160px" />
      <el-input v-model="invoiceTaxNo" placeholder="税号" style="width:160px" />
      <el-button type="primary" :disabled="rows.some((r) => !r.valid)" @click="checkout">结算下单</el-button>
    </div>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { newIdempotentKey } from '../api'

const router = useRouter()
const loading = ref(false)
const rows = ref([])
const addresses = ref([])
const addressId = ref(null)
const coupon = ref('')
const remark = ref('')
const pointsToUse = ref(0)
const invoiceTitle = ref('')
const invoiceTaxNo = ref('')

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
    const body = {
      couponCode: coupon.value || null,
      addressId: addressId.value,
      remark: remark.value || null,
      pointsToUse: pointsToUse.value || null,
      invoiceTitle: invoiceTitle.value || null,
      invoiceTaxNo: invoiceTaxNo.value || null
    }
    const idem = newIdempotentKey()
    const order = await http.post('/trade/orders', body, { headers: { 'X-Idempotent-Key': idem } })
    await http.post(`/trade/orders/${order.order.id}/pay`, null, { headers: { 'X-Idempotent-Key': newIdempotentKey() } })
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