<template>
  <div v-loading="loading">
    <h2 class="page-title" style="margin-bottom:16px">店铺概览</h2>

    <el-card class="shop-card" style="margin-bottom:20px">
      <template #header>店铺信息</template>
      <div v-if="shop" class="shop-head">
        <div>
          <p class="shop-name">{{ shop.name }}</p>
          <p class="shop-intro">{{ shop.intro || '暂无简介' }}</p>
          <el-tag :type="shop.status === 1 ? 'success' : 'info'" round>
            {{ shop.status === 1 ? '营业中' : '休息' }}
          </el-tag>
        </div>
      </div>
      <el-empty v-else description="未绑定店铺" />
    </el-card>

    <el-row v-if="stats" :gutter="16">
      <el-col :xs="12" :sm="6">
        <div class="stat-card">
          <div class="stat-card__label">相关订单</div>
          <div class="stat-card__value">{{ stats.orderCount }}</div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div class="stat-card">
          <div class="stat-card__label">待发货</div>
          <div class="stat-card__value">{{ stats.waitShipCount }}</div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div class="stat-card">
          <div class="stat-card__label">成交件数</div>
          <div class="stat-card__value">{{ stats.productSkuSold }}</div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div class="stat-card">
          <div class="stat-card__label">本店成交额</div>
          <div class="stat-card__value">¥{{ stats.revenue }}</div>
        </div>
      </el-col>
    </el-row>

    <el-card style="margin-top:20px">
      <template #header>本店低库存 SKU（&lt;10）</template>
      <el-table :data="lowStock" size="small" stripe>
        <el-table-column prop="skuId" label="SKU" width="100" />
        <el-table-column prop="available" label="可用" />
        <el-table-column prop="locked" label="锁定" />
      </el-table>
    </el-card>

    <el-card v-if="stats" style="margin-top:20px">
      <template #header>数据中心</template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="已支付及后续">{{ stats.paidCount }}</el-descriptions-item>
        <el-descriptions-item label="已完成">{{ stats.completedCount }}</el-descriptions-item>
      </el-descriptions>
      <p class="foot-hint">数据按本店商品参与的订单汇总，用于经营分析（课设 Mock）。</p>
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

<style scoped>
.shop-head {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.shop-name {
  margin: 0 0 8px;
  font-size: 20px;
  font-weight: 700;
}

.shop-intro {
  margin: 0 0 12px;
  color: var(--hc-muted);
  line-height: 1.5;
}

.foot-hint {
  margin: 12px 0 0;
  color: var(--hc-muted);
  font-size: 13px;
}
</style>