<template>
  <div>
    <PageHeader title="限时购" subtitle="抢购成功后将按限时价生成待支付订单" />
    <div v-loading="loading" class="grid">
      <el-card v-for="row in list" :key="row.itemId" shadow="hover" class="card">
        <el-tag type="warning" size="small">限时购</el-tag>
        <h3>{{ row.promotionTitle }}</h3>
        <p class="meta">sku_id {{ row.skuId }} · 剩余 {{ row.stockLeft }}</p>
        <p class="price">¥{{ row.flashPrice }}</p>
        <el-button type="primary" round @click="claimAndOrder(row)">抢购并下单</el-button>
      </el-card>
      <el-empty v-if="!loading && !list.length" description="暂无进行中的限时购" />
    </div>

    <el-dialog v-model="dialogVisible" title="确认收货地址" width="420px">
      <el-select v-model="addressId" placeholder="选择地址" style="width:100%">
        <el-option
          v-for="a in addresses"
          :key="a.id"
          :label="`${a.receiverName} ${a.receiverPhone}`"
          :value="a.id"
        />
      </el-select>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitFlashOrder">生成限时购订单</el-button>
      </template>
    </el-dialog>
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
const list = ref([])
const dialogVisible = ref(false)
const submitting = ref(false)
const addresses = ref([])
const addressId = ref(null)
const pendingItemId = ref(null)

onMounted(async () => {
  loading.value = true
  try {
    list.value = await http.get('/promotions/flash/ongoing')
  } finally {
    loading.value = false
  }
})

async function claimAndOrder(row) {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  try {
    await http.post(`/promotions/flash/items/${row.itemId}/claim`, null, {
      headers: { 'X-Idempotent-Key': newIdempotentKey() }
    })
    pendingItemId.value = row.itemId
    addresses.value = await http.get('/users/addresses')
    if (!addresses.value.length) {
      ElMessage.warning('请先添加收货地址')
      router.push('/addresses')
      return
    }
    addressId.value = addresses.value.find((a) => a.isDefault)?.id || addresses.value[0].id
    dialogVisible.value = true
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function submitFlashOrder() {
  if (!pendingItemId.value || !addressId.value) return
  submitting.value = true
  try {
    const detail = await http.post(
      '/trade/orders/flash',
      { flashItemId: pendingItemId.value, addressId: addressId.value },
      { headers: { 'X-Idempotent-Key': newIdempotentKey() } }
    )
    dialogVisible.value = false
    ElMessage.success('限时购订单已创建，请尽快支付')
    router.push(`/orders/${detail.order.id}`)
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
}
.card h3 {
  margin: 8px 0 4px;
  font-size: 16px;
}
.meta {
  color: var(--hc-muted);
  font-size: 13px;
}
.price {
  color: #dc2626;
  font-size: 22px;
  font-weight: 700;
  margin: 8px 0 12px;
}
</style>