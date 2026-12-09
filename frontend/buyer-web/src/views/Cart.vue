<template>
  <div>
    <PageHeader title="购物车" subtitle="确认商品与优惠后一键结算" />
    <el-card v-loading="loading">
      <el-table :data="rows" stripe>
        <el-table-column prop="productName" label="商品" min-width="140" />
        <el-table-column prop="skuName" label="规格" width="120" />
        <el-table-column prop="price" label="单价" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.valid ? 'success' : 'danger'" round effect="light">
              {{ row.valid ? '有效' : row.invalidReason }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !rows.length" description="购物车是空的，去首页逛逛吧" />
      <div class="hc-form-grid">
        <el-select v-model="addressId" placeholder="收货地址" style="width:240px" clearable>
          <el-option v-for="a in addresses" :key="a.id" :label="a.receiverName + ' ' + a.detail" :value="a.id" />
        </el-select>
        <el-input v-model="coupon" placeholder="优惠券码 HONOR10" style="width:160px" />
        <el-input v-model="remark" placeholder="订单备注" style="width:160px" />
        <el-input-number v-model="pointsToUse" :min="0" :step="100" controls-position="right" />
        <el-input v-model="invoiceTitle" placeholder="发票抬头" style="width:140px" />
        <el-input v-model="invoiceTaxNo" placeholder="税号" style="width:140px" />
        <el-button
          type="primary"
          size="large"
          :disabled="!rows.length || rows.some((r) => !r.valid)"
          @click="checkout"
        >
          结算下单
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { newIdempotentKey } from '../api'
import PageHeader from '../components/PageHeader.vue'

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
    else if (!addresses.value.length) ElMessage.warning('请先添加收货地址')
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
    ElMessage.success(`订单已创建：${order.order.orderNo}`)
    router.push(`/orders/${order.order.id}`)
  } catch (e) {
    ElMessage.error(e.message)
  }
}
</script>