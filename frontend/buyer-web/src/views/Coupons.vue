<template>
  <section class="reward-page">
    <RewardHeader title="优惠券中心" />
    <div class="reward-panel">
      <header class="reward-row">
        <div class="reward-switch">
          <button :aria-pressed="tab === 'claim'" @click="switchTab('claim')">
            领券大厅</button
          ><button :aria-pressed="tab === 'mine'" @click="switchTab('mine')">
            我的券包（{{ mine.length }}）
          </button>
        </div>
        <el-segmented
          v-if="tab === 'mine'"
          v-model="mineFilter"
          :options="['全部', '未使用', '已使用']"
        />
        <div v-else class="category-switch">
          <button
            v-for="c in ['', ...categories]"
            :key="c"
            :aria-pressed="catFilter === c"
            @click="catFilter = c"
          >
            {{ c || '全部' }}
          </button>
        </div>
      </header>
      <el-skeleton v-if="loading" animated />
      <el-empty v-else-if="failed" description="优惠券加载失败"
        ><el-button @click="reload">重试</el-button></el-empty
      >
      <div v-else-if="tickets.length" class="ticket-grid">
        <article
          class="ticket"
          v-for="row in tickets"
          :key="row.code"
          :class="{ spent: row.claimStatus === 'USED' }"
        >
          <div>
            <strong>¥{{ row.discountAmount }}</strong
            >满 {{ row.minAmount }} 元可用
          </div>
          <section>
            <h3>{{ row.title }}</h3>
            <p>{{ row.category || '通用' }} · {{ row.code }}</p>
            <template v-if="tab === 'claim'"
              ><el-button
                v-if="owned(row)"
                round
                plain
                @click="switchTab('mine')"
                >已领取 · 查看</el-button
              ><el-button
                v-else
                round
                type="primary"
                :loading="busy === row.code"
                :disabled="!!busy"
                @click="claim(row.code)"
                >立即领取</el-button
              ></template
            >
            <template v-else-if="row.claimStatus === 'USED'"
              ><b>已使用</b>
              <p v-if="row.usedOrderNo">订单 {{ row.usedOrderNo }}</p></template
            >
            <el-button
              v-else
              type="primary"
              round
              plain
              @click="router.push('/cart')"
              >去购物车使用</el-button
            >
          </section>
        </article>
      </div>
      <el-empty v-else description="暂无符合条件的优惠券" />
    </div>
  </section>
</template>
<script setup>
import RewardHeader from '../components/RewardHeader.vue'

import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { newIdempotentKey } from '../api'
import { useRoute } from 'vue-router'

const router = useRouter()
const loading = ref(false)
const route = useRoute()
const tab = computed(() => (route.query.tab === 'mine' ? 'mine' : 'claim'))
const busy = ref(''),
  failed = ref(false)
function switchTab(name) {
  router.replace({
    path: '/coupons',
    query: name === 'mine' ? { tab: 'mine' } : {},
  })
}
function owned(row) {
  return mine.value.some((c) => c.code === row.code)
}
const tickets = computed(() =>
  tab.value === 'mine' ? filteredMine.value : filteredAvailable.value,
)
const available = ref([])
const mine = ref([])
const catFilter = ref('')
const mineFilter = ref('全部')

const categories = computed(() => {
  const set = new Set(available.value.map((c) => c.category || '通用'))
  return [...set]
})

const filteredAvailable = computed(() => {
  if (!catFilter.value) return available.value
  return available.value.filter(
    (c) => (c.category || '通用') === catFilter.value,
  )
})

const filteredMine = computed(() => {
  if (mineFilter.value === '未使用')
    return mine.value.filter((m) => m.claimStatus === 'UNUSED')
  if (mineFilter.value === '已使用')
    return mine.value.filter((m) => m.claimStatus === 'USED')
  return mine.value
})

onMounted(async () => {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  await reload()
})

async function reload() {
  loading.value = true
  failed.value = false
  try {
    available.value = await http.get('/promotions/coupons')
    mine.value = await http.get('/promotions/coupons/mine/detail')
  } catch (e) {
    failed.value = true
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function claim(code) {
  if (busy.value) return
  busy.value = code
  try {
    await http.post(
      '/promotions/coupons/' + encodeURIComponent(code) + '/claim',
      null,
      { headers: { 'X-Idempotent-Key': newIdempotentKey() } },
    )
    ElMessage.success('领取成功')
    await reload()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    busy.value = ''
  }
}
</script>
