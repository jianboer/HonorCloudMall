<template>
  <div>
    <h2 class="page-title">运营概览</h2>
    <p class="page-subtitle">订单与库存关键指标 · 网关健康与补偿任务</p>

    <el-row :gutter="16" class="stat-grid">
      <el-col :xs="12" :sm="8" :md="6">
        <div class="stat-card">
          <div class="stat-card__label">订单总数</div>
          <div class="stat-card__value">{{ stats.orderCount }}</div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="6">
        <div class="stat-card stat-card--warn">
          <div class="stat-card__label">待支付</div>
          <div class="stat-card__value">{{ stats.createdCount }}</div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="6">
        <div class="stat-card">
          <div class="stat-card__label">待发货</div>
          <div class="stat-card__value">{{ stats.paidCount }}</div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="6">
        <div class="stat-card stat-card--ok">
          <div class="stat-card__label">运输中</div>
          <div class="stat-card__value">{{ stats.shippedCount }}</div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="6">
        <div class="stat-card stat-card--ok">
          <div class="stat-card__label">已完成</div>
          <div class="stat-card__value">{{ stats.completedCount }}</div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="6">
        <div class="stat-card stat-card--warn">
          <div class="stat-card__label">低库存 SKU (&lt;10)</div>
          <div class="stat-card__value">{{ lowStockCount }}</div>
          <router-link class="stat-card__link" to="/inventory?tab=low">查看明细 →</router-link>
        </div>
      </el-col>
      <el-col v-if="robustness" :xs="12" :sm="8" :md="6">
        <div class="stat-card stat-card--danger">
          <div class="stat-card__label">Outbox 死信</div>
          <div class="stat-card__value">{{ robustness.outboxDead }}</div>
          <router-link class="stat-card__link" to="/outbox">运维补偿 →</router-link>
        </div>
      </el-col>
      <el-col v-if="robustness" :xs="12" :sm="8" :md="6">
        <div class="stat-card stat-card--danger">
          <div class="stat-card__label">支付补偿 DEAD</div>
          <div class="stat-card__value">{{ robustness.payPostDead }}</div>
        </div>
      </el-col>
    </el-row>

    <el-card v-if="health">
      <template #header>微服务健康（网关聚合）</template>
      <el-descriptions :column="3" border size="small">
        <el-descriptions-item v-for="(v, k) in health" :key="k" :label="k">{{ v }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <RoleAgentPanel api-prefix="/search/agent/platform" title="平台运营 Agent" />

    <el-card style="margin-top:20px">
      <template #header>关于本后台</template>
      <p style="margin:0 0 8px;line-height:1.7;color:var(--hc-muted)">
        微服务：身份 / 商品 / 库存 / 交易 / 营销 / 售后 + 网关 + Redis 幂等与限流。
      </p>
      <p style="margin:0;line-height:1.7;color:var(--hc-muted)">
        工程说明见仓库 <code>docs/ENGINEERING.md</code>（tyf 分支 v1.7）。
      </p>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import http from '../api'
import RoleAgentPanel from '../components/RoleAgentPanel.vue'

const stats = reactive({ orderCount: 0, createdCount: 0, paidCount: 0, shippedCount: 0, completedCount: 0 })
const lowStockCount = ref(0)
const health = ref(null)
const robustness = ref(null)

onMounted(async () => {
  const token = localStorage.getItem('admin_token')
  const [data, low, healthRes, robust] = await Promise.all([
    http.get('/trade/admin/stats'),
    http.get('/inventory/admin/low-stock/count', { params: { threshold: 10 } }),
    fetch('/api/admin/health', { headers: token ? { Authorization: `Bearer ${token}` } : {} }).then((r) => r.json()),
    http.get('/trade/admin/robustness-stats').catch(() => null)
  ])
  Object.assign(stats, data)
  lowStockCount.value = low || 0
  health.value = healthRes && !healthRes.code ? healthRes : null
  robustness.value = robust
})
</script>