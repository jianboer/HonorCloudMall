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
    <el-divider />
    <h3>进行中限时购</h3>
    <el-table :data="ongoingFlash" size="small" style="margin-bottom:16px">
      <el-table-column prop="promotionTitle" label="活动" />
      <el-table-column prop="skuId" label="sku_id" width="88" />
      <el-table-column prop="flashPrice" label="限时价" width="90" />
      <el-table-column prop="stockLeft" label="剩余" width="80" />
    </el-table>
    <h3>发布限时购</h3>
    <el-form :model="flash" label-width="100px" style="max-width:640px">
      <el-form-item label="活动标题"><el-input v-model="flash.title" /></el-form-item>
      <el-form-item label="开始"><el-date-picker v-model="flash.startTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" /></el-form-item>
      <el-form-item label="结束"><el-date-picker v-model="flash.endTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" /></el-form-item>
      <el-form-item label="sku_id"><el-input-number v-model="flash.skuId" :min="1" /></el-form-item>
      <el-form-item label="product_id"><el-input-number v-model="flash.productId" :min="1" /></el-form-item>
      <el-form-item label="限时价"><el-input-number v-model="flash.flashPrice" :min="0" /></el-form-item>
      <el-form-item label="库存"><el-input-number v-model="flash.stockLimit" :min="1" /></el-form-item>
      <el-button type="primary" @click="saveFlash">发布限时购</el-button>
    </el-form>
    <el-divider />
    <h3>平台退货地址</h3>
    <el-input v-model="returnAddress" type="textarea" :rows="2" placeholder="买家售后页展示" style="max-width:640px" />
    <el-button type="primary" style="margin-top:8px" @click="saveReturnAddress">保存退货地址</el-button>
    <h3 style="margin-top:20px">发货后自动确认收货（天）</h3>
    <el-input-number v-model="autoConfirmDays" :min="1" :max="30" />
    <el-button type="primary" style="margin-left:8px" @click="saveAutoConfirmDays">保存</el-button>
    <p style="color:var(--hc-muted);font-size:13px">已发货超过该天数未手动确认时，trade 定时任务自动完成订单。</p>
    <el-divider />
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
const ongoingFlash = ref([])
const returnAddress = ref('')
const autoConfirmDays = ref(7)
const fullRules = ref([])
const fullRule = reactive({ title: '满300减50', minAmount: 300, reductionAmount: 50 })

onMounted(async () => {
  try {
    ongoingSeckill.value = await http.get('/promotions/seckill/ongoing')
    ongoingFlash.value = await http.get('/promotions/flash/ongoing')
    fullRules.value = await http.get('/promotions/full-reduction/rules')
    returnAddress.value = await http.get('/trade/settings/return-address')
    autoConfirmDays.value = await http.get('/trade/settings/order-auto-confirm-days')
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
const flash = reactive({
  title: '周末限时购',
  startTime: times.start,
  endTime: times.end,
  skuId: 101,
  productId: 1,
  flashPrice: 49.9,
  stockLimit: 100
})
const seckill = reactive({
  skuId: 101,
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

async function saveFlash() {
  await http.post('/promotions/flash/admin/save', {
    title: flash.title,
    startTime: flash.startTime,
    endTime: flash.endTime,
    items: [{
      skuId: flash.skuId,
      productId: flash.productId,
      flashPrice: flash.flashPrice,
      stockLimit: flash.stockLimit
    }]
  })
  ElMessage.success('限时购已发布')
  ongoingFlash.value = await http.get('/promotions/flash/ongoing')
}

async function saveReturnAddress() {
  await http.post('/trade/settings/admin/return-address', { value: returnAddress.value })
  ElMessage.success('退货地址已更新')
}

async function saveAutoConfirmDays() {
  await http.post('/trade/settings/admin/order-auto-confirm-days', { value: String(autoConfirmDays.value) })
  ElMessage.success('自动确认收货天数已更新')
}

async function saveSeckill() {
  await http.post('/promotions/seckill/admin/save', seckill)
  ElMessage.success('秒杀已发布')
  ongoingSeckill.value = await http.get('/promotions/seckill/ongoing')
}
</script>