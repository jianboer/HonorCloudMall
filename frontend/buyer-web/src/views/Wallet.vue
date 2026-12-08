<template>
  <el-card v-loading="loading" style="max-width:480px">
    <template #header>我的钱包</template>
    <p>余额：<strong>¥{{ wallet?.balance ?? 0 }}</strong></p>
    <el-input-number v-model="amount" :min="1" :step="100" />
    <el-button type="primary" style="margin-left:12px" @click="recharge">模拟充值</el-button>
    <p class="tip">支付订单时选择「余额支付」即可扣减钱包余额。</p>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const wallet = ref(null)
const amount = ref(500)

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  wallet.value = await http.get('/users/wallet')
})

async function recharge() {
  await http.post('/users/wallet/recharge', { amount: amount.value })
  ElMessage.success('充值成功')
  wallet.value = await http.get('/users/wallet')
}
</script>

<style scoped>
.tip { color: #909399; font-size: 13px; margin-top: 16px; }
</style>