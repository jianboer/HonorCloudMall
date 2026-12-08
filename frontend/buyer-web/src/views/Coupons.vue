<template>
  <el-card v-loading="loading" class="coupon-center">
    <template #header>优惠券中心</template>
    <el-tabs v-model="tab">
      <el-tab-pane label="领券大厅" name="claim">
        <el-radio-group v-model="catFilter" style="margin-bottom:12px">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button v-for="c in categories" :key="c" :value="c">{{ c }}</el-radio-button>
        </el-radio-group>
        <el-row :gutter="12">
          <el-col v-for="row in filteredAvailable" :key="row.code" :span="8">
            <el-card shadow="hover" class="coupon-ticket">
              <div class="amt">¥{{ row.discountAmount }}</div>
              <div class="meta">{{ row.title }}</div>
              <div class="meta">满 {{ row.minAmount }} 可用 · {{ row.category || '通用' }}</div>
              <el-button type="primary" size="small" @click="claim(row.code)">立即领取</el-button>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
      <el-tab-pane label="我的券包" name="mine">
        <el-segmented v-model="mineFilter" :options="['全部', '未使用', '已使用']" style="margin-bottom:12px" />
        <el-table :data="filteredMine" size="small">
          <el-table-column prop="code" label="券码" width="120" />
          <el-table-column prop="title" label="标题" />
          <el-table-column prop="category" label="分类" width="90" />
          <el-table-column prop="discountAmount" label="面额" width="80" />
          <el-table-column prop="claimStatus" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.claimStatus === 'USED' ? 'info' : 'success'">{{ row.claimStatus === 'USED' ? '已使用' : '未使用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="usedOrderNo" label="使用订单" width="140" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const available = ref([])
const mine = ref([])
const tab = ref('claim')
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
.coupon-ticket { text-align: center; margin-bottom: 12px; }
.amt { font-size: 28px; color: #f56c6c; font-weight: 700; }
.meta { color: #666; font-size: 13px; margin: 4px 0; }
</style>