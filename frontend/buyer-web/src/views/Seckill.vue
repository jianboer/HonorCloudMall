<template>
  <div>
    <PageHeader title="限时秒杀" subtitle="先到先得，抢购成功后请尽快下单" />
    <div v-loading="loading" class="seckill-grid">
      <el-card
        v-for="row in list"
        :key="row.id"
        shadow="hover"
        class="seckill-card"
      >
        <span class="seckill-badge">秒杀</span>
        <h3 class="seckill-title">{{ row.title }}</h3>
        <p class="seckill-meta">SKU #{{ row.skuId }}</p>
        <p class="seckill-price">
          <span class="label">秒杀价</span>
          <span class="amount">¥{{ row.seckillPrice }}</span>
        </p>
        <el-button type="danger" round class="seckill-btn" @click="claim(row.id)">立即抢购</el-button>
      </el-card>
      <el-empty v-if="!loading && !list.length" description="当前没有进行中的秒杀活动" class="seckill-empty" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http, { newIdempotentKey } from '../api'
import PageHeader from '../components/PageHeader.vue'

const loading = ref(false)
const list = ref([])

onMounted(async () => {
  loading.value = true
  try {
    list.value = await http.get('/promotions/seckill/ongoing')
  } finally {
    loading.value = false
  }
})

async function claim(id) {
  try {
    await http.post(`/promotions/seckill/${id}/claim`, null, { headers: { 'X-Idempotent-Key': newIdempotentKey() } })
    ElMessage.success('抢购成功，请尽快下单')
  } catch (e) {
    ElMessage.error(e.message)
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