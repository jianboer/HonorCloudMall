<template>
  <div>
    <PageHeader title="限时秒杀" subtitle="抢购成功后将按秒杀价生成待支付订单" />
    <div v-loading="loading" class="seckill-grid">
      <el-card
        v-for="row in list"
        :key="row.id"
        shadow="hover"
        class="seckill-card"
      >
        <span class="seckill-badge">秒杀</span>
        <h3 class="seckill-title">{{ row.title }}</h3>
        <p class="seckill-meta">sku_id {{ row.skuId }}</p>
        <p class="seckill-price">
          <span class="label">秒杀价</span>
          <span class="amount">¥{{ row.seckillPrice }}</span>
        </p>
        <el-button type="danger" round class="seckill-btn" @click="claimAndOrder(row)">抢购并下单</el-button>
      </el-card>
      <el-empty v-if="!loading && !list.length" description="当前没有进行中的秒杀活动" class="seckill-empty" />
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
        <el-button type="primary" :loading="submitting" @click="submitSeckillOrder">生成秒杀订单</el-button>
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
const pendingActivityId = ref(null)

onMounted(async () => {
  loading.value = true
  try {
    list.value = await http.get('/promotions/seckill/ongoing')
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
    await http.post(`/promotions/seckill/${row.id}/claim`, null, {
      headers: { 'X-Idempotent-Key': newIdempotentKey() }
    })
    pendingActivityId.value = row.id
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

async function submitSeckillOrder() {
  if (!pendingActivityId.value || !addressId.value) return
  submitting.value = true
  try {
    const detail = await http.post(
      '/trade/orders/seckill',
      { seckillActivityId: pendingActivityId.value, addressId: addressId.value },
      { headers: { 'X-Idempotent-Key': newIdempotentKey() } }
    )
    dialogVisible.value = false
    ElMessage.success('秒杀订单已创建，请尽快支付')
    router.push(`/orders/${detail.order.id}`)
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.seckill-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}

.seckill-card {
  position: relative;
  overflow: hidden;
  background: linear-gradient(160deg, #fff 0%, #fff1f2 100%) !important;
  border: 1px solid rgba(244, 63, 94, 0.12) !important;
}

.seckill-badge {
  position: absolute;
  top: 14px;
  right: 14px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.06em;
  color: #fff;
  background: var(--hc-gradient-warm);
  padding: 4px 10px;
  border-radius: 999px;
}

.seckill-title {
  margin: 0 0 8px;
  font-size: 18px;
  font-weight: 700;
  padding-right: 48px;
}

.seckill-meta {
  margin: 0 0 16px;
  color: var(--hc-muted);
  font-size: 13px;
}

.seckill-price {
  margin: 0 0 20px;
}

.seckill-price .label {
  display: block;
  font-size: 12px;
  color: var(--hc-muted);
  margin-bottom: 4px;
}

.seckill-price .amount {
  font-size: 32px;
  font-weight: 800;
  color: var(--hc-accent);
  letter-spacing: -0.03em;
}

.seckill-btn {
  width: 100%;
}

.seckill-empty {
  grid-column: 1 / -1;
}
</style>