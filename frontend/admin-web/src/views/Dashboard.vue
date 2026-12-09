<template>
  <div>
    <el-row :gutter="16">
      <el-col :span="6"><el-statistic title="订单总数" :value="stats.orderCount" /></el-col>
      <el-col :span="6"><el-statistic title="待支付" :value="stats.createdCount" /></el-col>
      <el-col :span="6"><el-statistic title="待发货" :value="stats.paidCount" /></el-col>
      <el-col :span="6"><el-statistic title="运输中" :value="stats.shippedCount" /></el-col>
      <el-col :span="6"><el-statistic title="已完成" :value="stats.completedCount" /></el-col>
      <el-col :span="6">
        <el-statistic title="低库存 SKU (<10)" :value="lowStockCount" />
        <router-link to="/inventory?tab=low" style="font-size:12px">查看低库存明细 →</router-link>
      </el-col>
      <el-col v-if="robustness" :span="6">
        <el-statistic title="Outbox 死信" :value="robustness.outboxDead" />
        <router-link to="/outbox" style="font-size:12px">运维补偿 →</router-link>
      </el-col>
      <el-col v-if="robustness" :span="6">
        <el-statistic title="支付补偿 DEAD" :value="robustness.payPostDead" />
      </el-col>
    </el-row>
    <el-card v-if="health" style="margin-top:16px">
      <template #header>微服务健康（网关聚合）</template>
      <el-descriptions :column="3" border size="small">
        <el-descriptions-item v-for="(v, k) in health" :key="k" :label="k">{{ v }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
    <el-card style="margin-top:24px">
      <h2>HonorCloudMall 管理后台</h2>
      <p>微服务：身份 / 商品 / 库存 / 交易 / 营销 / 售后 + 网关 + Redis 幂等/限流/秒杀库存</p>
      <p>库表增量：<code>migrate-v0.5.sql</code>；说明见仓库 <code>docs/ENGINEERING.md</code></p>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import http from '../api'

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