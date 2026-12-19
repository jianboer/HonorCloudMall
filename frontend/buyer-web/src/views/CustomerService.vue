<template>
  <div class="service-area">
    <ServiceHeader
      title="客户服务"
      subtitle="常见问题与消息中心 · 7×24 自助服务"
    />
    <el-row :gutter="20">
      <el-col :xs="24" :md="14">
        <el-card shadow="never">
          <template #header>常见问题</template>
          <el-collapse accordion>
            <el-collapse-item v-for="f in faqs" :key="f.q" :title="f.q">
              <p>{{ f.a }}</p>
            </el-collapse-item>
          </el-collapse>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="10">
        <el-card shadow="never">
          <template #header>联系我们</template>
          <p class="contact-line">平台客服热线（演示）：<b>400-888-6688</b></p>
          <p class="contact-line">服务时间：9:00 — 22:00</p>
          <el-alert
            type="info"
            :closable="false"
            show-icon
            style="margin: 12px 0"
          >
            订单问题可在订单详情点击「联系客服」，与平台在线沟通并自动关联物流状态；客服回复将推送到「消息通知」。
          </el-alert>
          <el-button type="primary" @click="$router.push('/consults')"
            >订单客服记录</el-button
          >
          <el-button @click="$router.push('/notifications')"
            >消息中心</el-button
          >
          <el-button @click="$router.push('/aftersales')">我的售后</el-button>
        </el-card>
        <el-card shadow="never" style="margin-top: 16px">
          <template #header>快捷服务</template>
          <div class="quick">
            <el-button round @click="$router.push('/orders')">查订单</el-button>
            <el-button round @click="$router.push('/innovation?tab=diag')"
              >故障自检</el-button
            >
            <el-button round @click="$router.push('/wallet')"
              >钱包余额</el-button
            >
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import ServiceHeader from '../components/ServiceHeader.vue'

const faqs = [
  {
    q: '如何查询售后进度？',
    a: '打开「我的售后」，找到对应订单，点击「查看进度」阅读审核结果和处理记录。',
  },
  {
    q: '如何查看物流？',
    a: '在「我的订单」点击「物流」，或进入订单详情查看轨迹与地图演示。',
  },
  { q: '满多少包邮？', a: '单笔实付满 99 元免运费（以结算页为准）。' },
  {
    q: '优惠券怎么用？',
    a: '购物车结算时从「我的优惠券」选择可用券，系统会自动试算优惠金额。',
  },
  {
    q: '如何申请退换货？',
    a: '已支付/已收货订单可在订单页「申请售后」，勾选原因并选择退款类型。',
  },
  {
    q: '余额支付失败怎么办？',
    a: '请到「我的钱包」充值（演示环境为模拟充值），或改用模拟支付完成课设演示。',
  },
]
</script>

<style scoped>
.contact-line {
  margin: 0 0 8px;
  font-size: 14px;
  color: var(--hc-text);
}
.quick {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
</style>
