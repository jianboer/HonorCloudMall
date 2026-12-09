<template>
  <div v-loading="loading">
    <el-card style="margin-bottom:16px">
      <template #header>店铺信息</template>
      <div v-if="shop">
        <p><b>{{ shop.name }}</b></p>
        <p>{{ shop.intro }}</p>
        <p>状态：{{ shop.status === 1 ? '营业中' : '休息' }}</p>
      </div>
      <el-empty v-else description="未绑定店铺" />
    </el-card>
    <el-row v-if="stats" :gutter="16">
      <el-col :span="6"><el-statistic title="相关订单" :value="stats.orderCount" /></el-col>
      <el-col :span="6"><el-statistic title="待发货" :value="stats.waitShipCount" /></el-col>
      <el-col :span="6"><el-statistic title="成交件数" :value="stats.productSkuSold" /></el-col>
      <el-col :span="6"><el-statistic title="本店成交额" :value="stats.revenue" prefix="¥" /></el-col>
    </el-row>
    <el-card style="margin-top:16px">
      <template #header>本店低库存 SKU（&lt;10）</template>
      <el-table :data="lowStock" size="small">
        <el-table-column prop="skuId" label="SKU" width="100" />
        <el-table-column prop="available" label="可用" />
        <el-table-column prop="locked" label="锁定" />
      </el-table>
    </el-card>
    <el-card v-if="stats" style="margin-top:16px">
      <template #header>数据中心</template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="已支付及后续">{{ stats.paidCount }}</el-descriptions-item>
        <el-descriptions-item label="已完成">{{ stats.completedCount }}</el-descriptions-item>
      </el-descriptions>
      <p style="margin-top:12px;color:#909399">数据按本店商品参与的订单汇总，用于经营分析（课设 Mock）。</p>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const loading = ref(false)
const shop = ref(null)
const stats = ref(null)
const lowStock = ref([])

onMounted(async () => {
  loading.value = true
  try {
    const [s, st, low] = await Promise.all([
      http.get('/merchant/shop'),
      http.get('/merchant/orders/stats'),
      http.get('/inventory/merchant/low-stock', { params: { threshold: 10 } })
    ])
    shop.value = s
    stats.value = st
    lowStock.value = low || []
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
})
</script>