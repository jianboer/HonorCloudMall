<template>
  <section class="reward-page">
    <RewardHeader title="会员中心" />
    <div v-loading="loading">
      <el-empty v-if="!loading && !points" description="会员信息加载失败"
        ><el-button @click="loadAll">重试</el-button></el-empty
      >
      <template v-if="points">
        <div class="reward-hero">
          <Crown />
          <div>
            <small>当前等级</small>
            <h2>{{ tierNames[points.tier] || points.tier }}</h2>
          </div>
          <div>
            <small>积分获取倍率</small><strong>× {{ points.earnRate }}</strong>
          </div>
          <router-link to="/points-mall"
            ><small>可用积分 · 去兑换 →</small
            ><strong>{{ points.balance }}</strong></router-link
          >
        </div>
        <div class="plan-grid">
          <article
            v-for="p in plans"
            :key="p.tier"
            class="tier-plan"
            :class="{ gold: p.tier === 'GOLD' }"
          >
            <header class="reward-row">
              <h2><Crown :size="22" />{{ p.title }}</h2>
              <b>{{ p.perks }}</b>
            </header>
            <template v-if="!planDisabled(p.tier)">
              <p v-if="quote(p).upgrade">
                银卡补差升级 · 原价 {{ p.pointsCost }} 积分或
                {{ money(p.walletCost) }}
              </p>
              <p v-else>选择一种方式升级</p>
              <div class="plan-actions">
                <el-button
                  v-for="method in ['POINTS', 'WALLET']"
                  :key="method"
                  round
                  :plain="method === 'WALLET'"
                  type="primary"
                  :loading="upgradingKey === p.tier + '-' + method"
                  :disabled="!!upgradingKey"
                  @click="upgrade(p.tier, method)"
                >
                  {{
                    method === 'POINTS'
                      ? quote(p).pointsCost + ' 积分升级'
                      : '余额支付 ' + money(quote(p).walletCost)
                  }}
                </el-button>
              </div>
            </template>
            <p v-else class="owned">
              <BadgeCheck :size="18" />{{
                points.tier === p.tier ? '当前等级' : '已享有该等级权益'
              }}
            </p>
          </article>
        </div>
        <PointsLedger :rows="ledger" />
      </template>
    </div>
  </section>
</template>
<script setup>
import { Crown, BadgeCheck } from '@lucide/vue'
import RewardHeader from '../components/RewardHeader.vue'
import PointsLedger from '../components/PointsLedger.vue'
import { money } from '../utils/cartLines'
const tierNames = { NORMAL: '普通会员', SILVER: '银卡会员', GOLD: '金卡会员' }

import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http, { newIdempotentKey } from '../api'

const router = useRouter()
const loading = ref(false)
const points = ref(null)
const plans = ref([])
const ledger = ref([])
const upgradingKey = ref('')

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
      http.get('/users/points/ledger'),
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

function planDisabled(tier) {
  const currentRank = tierRank[points.value?.tier] ?? 0
  const targetRank = tierRank[tier] ?? 0
  return currentRank >= targetRank
}

function quote(plan) {
  const p = points.value
  const silver = plans.value.find((x) => x.tier === 'SILVER')
  const upgrade =
    p?.tierLocked === 1 &&
    p?.tier === 'SILVER' &&
    plan.tier === 'GOLD' &&
    silver
  if (upgrade) {
    return {
      upgrade: true,
      pointsCost: Math.max(0, plan.pointsCost - silver.pointsCost),
      walletCost: Math.max(
        0,
        Number(plan.walletCost) - Number(silver.walletCost),
      ),
    }
  }
  return {
    upgrade: false,
    pointsCost: plan.pointsCost,
    walletCost: plan.walletCost,
  }
}

async function upgrade(tier, payType) {
  if (planDisabled(tier)) {
    ElMessage.warning('当前会员等级已不低于该套餐')
    return
  }
  const plan = plans.value.find((x) => x.tier === tier)
  if (!plan) return
  const cost = quote(plan)
  if (payType === 'POINTS' && (points.value?.balance ?? 0) < cost.pointsCost) {
    ElMessage.warning('积分不足，无法升级')
    return
  }
  const key = `${tier}-${payType}`
  if (upgradingKey.value) return
  upgradingKey.value = key
  try {
    const amount =
      payType === 'POINTS'
        ? cost.pointsCost + ' 积分'
        : '钱包余额 ' + money(cost.walletCost)
    await ElMessageBox.confirm(
      '将使用' + amount + '升级为' + plan.title + '，确认继续吗？',
      '确认升级',
      { confirmButtonText: '确认升级', cancelButtonText: '取消' },
    )

    points.value = await http.post(
      '/users/points/upgrade-tier',
      { tier, payType },
      { headers: { 'X-Idempotent-Key': newIdempotentKey() } },
    )
    ElMessage.success('升级成功')
    await loadAll()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close')
      ElMessage.error(e.message || '升级失败')
  } finally {
    upgradingKey.value = ''
  }
}
</script>
