<template>
  <el-card>
    <h3>新建优惠券</h3>
    <el-form :model="coupon" label-width="100px" style="max-width:720px">
      <el-form-item label="券码"><el-input v-model="coupon.code" /></el-form-item>
      <el-form-item label="标题"><el-input v-model="coupon.title" /></el-form-item>
      <el-form-item label="面额"><el-input-number v-model="coupon.discountAmount" :min="1" /></el-form-item>
      <el-form-item label="门槛"><el-input-number v-model="coupon.minAmount" :min="0" /></el-form-item>
      <el-form-item label="分类"><el-input v-model="coupon.category" placeholder="通用" /></el-form-item>
      <el-form-item label="开始时间">
        <el-date-picker v-model="coupon.startTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" />
      </el-form-item>
      <el-form-item label="结束时间">
        <el-date-picker v-model="coupon.endTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="saveCoupon">保存优惠券</el-button>
      </el-form-item>
    </el-form>
    <el-divider />
    <h3>满减规则</h3>
    <el-table :data="fullRules" size="small" style="margin-bottom:12px">
      <el-table-column prop="title" label="活动" />
      <el-table-column prop="minAmount" label="门槛" width="100" />
      <el-table-column prop="reductionAmount" label="减免" width="100" />
    </el-table>
    <el-form :model="fullRule" inline>
      <el-input v-model="fullRule.title" placeholder="标题" style="width:140px" />
      <el-input-number v-model="fullRule.minAmount" :min="1" style="margin-left:8px" />
      <el-input-number v-model="fullRule.reductionAmount" :min="1" style="margin-left:8px" />
      <el-button type="primary" style="margin-left:8px" @click="saveFullRule">新增满减</el-button>
    </el-form>
    <el-divider />
    <h3>进行中秒杀</h3>
    <el-table :data="ongoingSeckill" size="small" style="margin-bottom:16px">
      <el-table-column prop="title" label="活动" />
      <el-table-column prop="skuId" label="sku_id" width="88" />
      <el-table-column prop="seckillPrice" label="秒杀价" width="90" />
      <el-table-column prop="soldCount" label="已售" width="80" />
    </el-table>
    <h3>发布秒杀</h3>
    <el-form :model="seckill" label-width="100px" style="max-width:640px">
      <el-form-item label="sku_id"><el-input-number v-model="seckill.skuId" :min="1" /></el-form-item>
      <el-form-item label="标题"><el-input v-model="seckill.title" /></el-form-item>
      <el-form-item label="秒杀价"><el-input-number v-model="seckill.seckillPrice" :min="0" /></el-form-item>
      <el-form-item label="库存"><el-input-number v-model="seckill.stockLimit" :min="1" /></el-form-item>
      <el-button type="primary" @click="saveSeckill">发布秒杀</el-button>
    </el-form>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

function defaultCouponTimes() {
  const start = new Date()
  const end = new Date(Date.now() + 30 * 86400000)
  const fmt = (d) => {
    const p = (n) => String(n).padStart(2, '0')
    return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}T${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`
  }
  return { start: fmt(start), end: fmt(end) }
}

const times = defaultCouponTimes()
const ongoingSeckill = ref([])
const fullRules = ref([])
const fullRule = reactive({ title: '满300减50', minAmount: 300, reductionAmount: 50 })

onMounted(async () => {
  try {
    ongoingSeckill.value = await http.get('/promotions/seckill/ongoing')
    fullRules.value = await http.get('/promotions/full-reduction/rules')
  } catch { /* ignore */ }
})

const coupon = reactive({
  code: '',
  title: '',
  discountAmount: 10,
  minAmount: 100,
  category: '通用',
  startTime: times.start,
  endTime: times.end
})
const seckill = reactive({
  skuId: 1,
  title: '限时秒杀',
  seckillPrice: 9.9,
  stockLimit: 50,
  startTime: new Date().toISOString().slice(0, 19),
  endTime: new Date(Date.now() + 86400000).toISOString().slice(0, 19)
})

async function saveFullRule() {
  await http.post('/promotions/full-reduction/admin/save', fullRule)
  ElMessage.success('满减已创建')
  fullRules.value = await http.get('/promotions/full-reduction/rules')
}

async function saveCoupon() {
  await http.post('/promotions/coupons/admin/save', coupon)
  ElMessage.success('优惠券已创建')
}

async function saveSeckill() {
  await http.post('/promotions/seckill/admin/save', seckill)
  ElMessage.success('秒杀已发布')
  ongoingSeckill.value = await http.get('/promotions/seckill/ongoing')
}
</script>