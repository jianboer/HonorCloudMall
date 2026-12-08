<template>
  <el-card>
    <h3>新建优惠券</h3>
    <el-form :model="coupon" inline>
      <el-input v-model="coupon.code" placeholder="码" style="width:100px" />
      <el-input v-model="coupon.title" placeholder="标题" style="width:140px;margin-left:8px" />
      <el-input-number v-model="coupon.discountAmount" :min="1" style="margin-left:8px" />
      <el-input-number v-model="coupon.minAmount" :min="0" style="margin-left:8px" />
      <el-button type="primary" style="margin-left:8px" @click="saveCoupon">保存</el-button>
    </el-form>
    <el-divider />
    <h3>秒杀活动</h3>
    <el-form :model="seckill" label-width="100px" style="max-width:640px">
      <el-form-item label="SKU"><el-input-number v-model="seckill.skuId" :min="1" /></el-form-item>
      <el-form-item label="标题"><el-input v-model="seckill.title" /></el-form-item>
      <el-form-item label="秒杀价"><el-input-number v-model="seckill.seckillPrice" :min="0" /></el-form-item>
      <el-form-item label="库存"><el-input-number v-model="seckill.stockLimit" :min="1" /></el-form-item>
      <el-button type="primary" @click="saveSeckill">发布秒杀</el-button>
    </el-form>
  </el-card>
</template>

<script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const coupon = reactive({ code: '', title: '', discountAmount: 10, minAmount: 100 })
const seckill = reactive({
  skuId: 1,
  title: '限时秒杀',
  seckillPrice: 9.9,
  stockLimit: 50,
  startTime: new Date().toISOString().slice(0, 19),
  endTime: new Date(Date.now() + 86400000).toISOString().slice(0, 19)
})

async function saveCoupon() {
  await http.post('/promotions/coupons/admin/save', coupon)
  ElMessage.success('优惠券已创建')
}

async function saveSeckill() {
  await http.post('/promotions/seckill/admin/save', seckill)
  ElMessage.success('秒杀已发布')
}
</script>