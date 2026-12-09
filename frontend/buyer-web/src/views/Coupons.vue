<template>
  <div>
    <PageHeader title="优惠券中心" subtitle="领券下单更省，满减可叠加活动" />
    <el-card v-loading="loading" class="coupon-center">
      <el-tabs v-model="tab">
        <el-tab-pane label="领券大厅" name="claim">
          <el-radio-group v-model="catFilter" class="cat-filter">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button v-for="c in categories" :key="c" :value="c">{{ c }}</el-radio-button>
          </el-radio-group>
          <el-row :gutter="16">
            <el-col v-for="row in filteredAvailable" :key="row.code" :xs="24" :sm="12" :md="8">
              <div class="coupon-ticket">
                <div class="coupon-ticket__left">
                  <span class="amt">¥{{ row.discountAmount }}</span>
                  <span class="cond">满 {{ row.minAmount }} 可用</span>
                </div>
                <div class="coupon-ticket__right">
                  <p class="coupon-title">{{ row.title }}</p>
                  <p class="coupon-cat">{{ row.category || '通用券' }}</p>
                  <el-button type="primary" size="small" round @click="claim(row.code)">立即领取</el-button>
                </div>
              </div>
            </el-col>
          </el-row>
          <el-empty v-if="!filteredAvailable.length" description="暂无可用优惠券" />
        </el-tab-pane>
        <el-tab-pane label="我的券包" name="mine">
          <el-segmented v-model="mineFilter" :options="['全部', '未使用', '已使用']" style="margin-bottom:12px" />
          <el-table :data="filteredMine" size="small" stripe>
            <el-table-column prop="code" label="券码" width="120" />
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="category" label="分类" width="90" />
            <el-table-column prop="discountAmount" label="面额" width="80" />
            <el-table-column prop="claimStatus" label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.claimStatus === 'USED' ? 'info' : 'success'" round effect="light">
                  {{ row.claimStatus === 'USED' ? '已使用' : '未使用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="usedOrderNo" label="使用订单" width="140" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'
import PageHeader from '../components/PageHeader.vue'

const router = useRouter()
const loading = ref(false)
const tab = ref('claim')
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
  return available.value.filter((c) => (c.category || '通用') === catFilter.value)
})

const filteredMine = computed(() => {
  if (mineFilter.value === '未使用') return mine.value.filter((m) => m.claimStatus === 'UNUSED')
  if (mineFilter.value === '已使用') return mine.value.filter((m) => m.claimStatus === 'USED')
  return mine.value
})

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  await reload()
})

async function reload() {
  loading.value = true
  try {
    available.value = await http.get('/promotions/coupons')
    mine.value = await http.get('/promotions/coupons/mine/detail')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function claim(code) {
  await http.post(`/promotions/coupons/${code}/claim`)
  ElMessage.success('领取成功')
  reload()
}
</script>

<style scoped>
.cat-filter {
  margin-bottom: 20px;
}

.coupon-ticket {
  display: flex;
  margin-bottom: 16px;
  border-radius: var(--hc-radius);
  overflow: hidden;
  box-shadow: var(--hc-shadow);
  min-height: 120px;
  background: #fff;
}

.coupon-ticket__left {
  flex: 0 0 100px;
  background: var(--hc-gradient-warm);
  color: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 12px;
}

.coupon-ticket__left .amt {
  font-size: 26px;
  font-weight: 800;
  line-height: 1;
}

.coupon-ticket__left .cond {
  font-size: 11px;
  margin-top: 8px;
  opacity: 0.95;
  text-align: center;
}

.coupon-ticket__right {
  flex: 1;
  padding: 16px 18px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 8px;
}

.coupon-title {
  margin: 0;
  font-weight: 600;
  font-size: 15px;
}

.coupon-cat {
  margin: 0;
  font-size: 12px;
  color: var(--hc-muted);
}
</style>