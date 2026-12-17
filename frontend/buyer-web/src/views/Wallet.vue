<template>
  <div v-loading="loading">
    <PageHeader title="我的钱包" subtitle="模拟充值，下单时可选余额支付" />
    <div class="wallet-balance">
      <p class="wallet-label">可用余额</p>
      <p class="wallet-amount">¥{{ wallet?.balance ?? '0.00' }}</p>
    </div>
    <el-card style="max-width:480px">
      <template #header>模拟充值</template>
      <div class="recharge-row">
        <el-input-number v-model="amount" :min="1" :step="100" size="large" controls-position="right" />
        <el-button type="primary" size="large" @click="recharge">充值</el-button>
      </div>
      <p class="tip">支付订单时选择「余额支付」即可扣减钱包余额。</p>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'
import PageHeader from '../components/PageHeader.vue'

const router = useRouter()
const loading = ref(false)
const wallet = ref(null)
const amount = ref(500)

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  loading.value = true
  try {
    wallet.value = await http.get('/users/wallet')
  } finally {
    loading.value = false
  }
})

async function recharge() {
  await http.post('/users/wallet/recharge', { amount: amount.value })
  ElMessage.success('充值成功')
  wallet.value = await http.get('/users/wallet')
}
</script>

<style scoped>
.wallet-balance {
  max-width: 480px;
  margin-bottom: 20px;
  padding: 28px 32px;
  border-radius: var(--hc-radius);
  background: var(--hc-gradient-brand);
  color: #fff;
  box-shadow: 0 12px 36px rgba(37, 99, 235, 0.25);
}

.wallet-label {
  margin: 0 0 8px;
  font-size: 14px;
  opacity: 0.9;
}

.wallet-amount {
  margin: 0;
  font-size: 40px;
  font-weight: 800;
  letter-spacing: -0.03em;
}

.recharge-row {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.tip {
  color: var(--hc-muted);
  font-size: 13px;
  margin-top: 16px;
  line-height: 1.6;
}
</style>