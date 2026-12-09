<template>
  <el-card v-loading="loading">
    <template #header>会员中心</template>
    <p v-if="points">
      当前：{{ points.tier }} · 积分 {{ points.balance }} · 倍率 ×{{ points.earnRate }}
      <el-tag v-if="points.tierLocked === 1" type="success" size="small" style="margin-left:8px">已购付费会员</el-tag>
    </p>
    <el-row :gutter="16">
      <el-col v-for="p in plans" :key="p.tier" :span="12">
        <el-card shadow="hover" class="plan">
          <h3>{{ p.title }}</h3>
          <p>{{ p.perks }}</p>
          <p>积分价 {{ p.pointsCost }} / 钱包 ¥{{ p.walletCost }}</p>
          <el-button
            type="primary"
            size="small"
            :loading="upgradingKey === `${p.tier}-POINTS`"
            :disabled="upgradeDisabled"
            @click="upgrade(p.tier, 'POINTS')"
          >
            积分升级
          </el-button>
          <el-button
            type="warning"
            size="small"
            :loading="upgradingKey === `${p.tier}-WALLET`"
            :disabled="upgradeDisabled"
            @click="upgrade(p.tier, 'WALLET')"
          >
            余额购买
          </el-button>
        </el-card>
      </el-col>
    </el-row>
    <el-divider />
    <h4>积分流水</h4>
    <el-table :data="ledger" size="small">
      <el-table-column prop="createdAt" label="时间" width="180" />
      <el-table-column prop="delta" label="变动" width="80" />
      <el-table-column prop="reason" label="说明" />
    </el-table>
  </el-card>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { newIdempotentKey } from '../api'

const router = useRouter()
const loading = ref(false)
const points = ref(null)
const plans = ref([])
const ledger = ref([])
const upgradingKey = ref('')

const upgradeDisabled = computed(() => points.value?.tierLocked === 1)

const tierRank = { NORMAL: 0, SILVER: 1, GOLD: 2 }

onMounted(async () => {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  await loadAll()
})

async function loadAll() {
  loading.value = true
  try {
    const [p, pl, lg] = await Promise.all([
      http.get('/users/points'),
      http.get('/users/points/tier-plans'),
      http.get('/users/points/ledger')
    ])
    points.value = p
    plans.value = pl
    ledger.value = lg
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function upgrade(tier, payType) {
  if (upgradeDisabled.value) {
    ElMessage.warning('您已购买付费会员，无需重复购买')
    return
  }
  const plan = plans.value.find((x) => x.tier === tier)
  if (!plan) return
  const currentRank = tierRank[points.value?.tier] ?? 0
  const targetRank = tierRank[tier] ?? 0
  if (currentRank >= targetRank) {
    ElMessage.warning('当前会员等级已不低于该套餐')
    return
  }
  if (payType === 'POINTS' && (points.value?.balance ?? 0) < plan.pointsCost) {
    ElMessage.warning('积分不足，无法升级')
    return
  }
  const key = `${tier}-${payType}`
  if (upgradingKey.value) return
  upgradingKey.value = key
  try {
    points.value = await http.post(
      '/users/points/upgrade-tier',
      { tier, payType },
      { headers: { 'X-Idempotent-Key': newIdempotentKey() } }
    )
    ElMessage.success('升级成功')
    ledger.value = await http.get('/users/points/ledger')
  } catch (e) {
    ElMessage.error(e.message || '升级失败')
  } finally {
    upgradingKey.value = ''
  }
}
</script>

<style scoped>
.plan {
  margin-bottom: 12px;
}
</style>