<template>
  <section class="reward-page">
    <RewardHeader title="我的钱包" />
    <div class="reward-hero" v-loading="loading">
      <Wallet />
      <div>
        <small>可用余额（元）</small
        ><strong>{{ wallet ? money(wallet.balance) : '—' }}</strong>
      </div>
      <router-link to="/orders">查看我的订单 →</router-link>
    </div>
    <section class="reward-panel">
      <h2>模拟充值</h2>
      <p>充值后可在收银台选择余额支付，不涉及真实资金。</p>
      <div class="presets">
        <button
          v-for="v in [50, 100, 200, 500, 1000]"
          :key="v"
          :aria-pressed="amount === v"
          @click="amount = v"
        >
          ¥{{ v }}
        </button>
      </div>
      <div class="recharge">
        <span>充值金额</span
        ><el-input-number
          v-model="amount"
          :min="1"
          :precision="2"
          :controls="false"
          aria-label="充值金额"
        />
        <el-button
          round
          type="primary"
          :loading="saving"
          :disabled="!wallet || !amount"
          @click="recharge"
          >模拟充值</el-button
        >
        <el-button v-if="!wallet && !loading" @click="load"
          >重新加载余额</el-button
        >
      </div>
    </section>
  </section>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { Wallet } from '@lucide/vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import RewardHeader from '../components/RewardHeader.vue'
import { money } from '../utils/cartLines'
import http, { newIdempotentKey } from '../api'
const router = useRouter()
const amount = ref(500),
  wallet = ref(null),
  loading = ref(false),
  saving = ref(false)
onMounted(load)
async function load() {
  if (!localStorage.getItem('token')) return router.replace('/login')
  loading.value = true
  try {
    wallet.value = await http.get('/users/wallet')
  } catch (e) {
    wallet.value = null
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
async function recharge() {
  if (saving.value || !amount.value) return
  saving.value = true
  const value = amount.value
  try {
    await ElMessageBox.confirm(
      '将向商城钱包模拟充值 ' + money(value),
      '确认金额',
      { confirmButtonText: '确认充值', cancelButtonText: '取消' },
    )
    await http.post(
      '/users/wallet/recharge',
      { amount: value },
      { headers: { 'X-Idempotent-Key': newIdempotentKey() } },
    )
    ElMessage.success('充值成功')
    await load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close')
      ElMessage.error(e.message || '充值失败')
  } finally {
    saving.value = false
  }
}
</script>
