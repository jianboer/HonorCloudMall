<script setup>
import { Crown, Wallet, Gift, Ticket, Zap, Timer, Users } from '@lucide/vue'
import '../styles/rewards.css'
defineProps({ title: String, events: Boolean })
const account = [
  ['/member', '会员中心', Crown],
  ['/wallet', '我的钱包', Wallet],
  ['/points-mall', '积分商城', Gift],
  ['/coupons', '优惠券中心', Ticket],
]
const promos = [
  ['/seckill', '限时秒杀', Zap],
  ['/flash', '限时购', Timer],
  ['/group-buy', '拼团特惠', Users],
]
</script>
<template>
  <header class="reward-head">
    <h1>{{ title }}</h1>
    <nav :aria-label="events ? '活动导航' : '账户权益'">
      <router-link
        v-for="[path, label, icon] in events ? promos : account"
        :key="path"
        :to="path"
        ><component :is="icon" :size="16" />{{ label }}</router-link
      >
    </nav>
  </header>
</template>
