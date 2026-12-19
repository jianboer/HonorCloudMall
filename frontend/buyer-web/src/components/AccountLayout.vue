<script setup>
import {
  UserRound,
  MapPin,
  Mail,
  Heart,
  History,
  Store,
  Tags,
  Bell,
  ReceiptText,
  Package,
  Headset,
} from '@lucide/vue'
import { watch } from 'vue'
import { useRoute } from 'vue-router'
import '../styles/account.css'
const groups = [
  [
    '我的账户',
    [
      ['/profile', '个人资料', UserRound],
      ['/addresses', '收货地址', MapPin],
      ['/notifications', '消息中心', Mail],
    ],
  ],
  [
    '收藏与关注',
    [
      ['/favorites', '我的收藏', Heart],
      ['/footprints', '浏览足迹', History],
      ['/shop-follows', '关注的店铺', Store],
      ['/brand-follows', '关注的品牌', Tags],
      ['/product-alerts', '商品提醒', Bell],
    ],
  ],
  [
    '交易服务',
    [
      ['/orders', '我的订单', Package],
      ['/invoices', '我的发票', ReceiptText],
      ['/service', '客户服务', Headset],
    ],
  ],
]
const route = useRoute()
watch(
  () => route.path,
  () => window.scrollTo(0, 0),
  { immediate: true },
)
</script>
<template>
  <div class="account-shell">
    <nav class="account-nav" aria-label="个人中心导航">
      <section v-for="[title, links] in groups" :key="title">
        <h2>{{ title }}</h2>
        <router-link v-for="[path, label, icon] in links" :key="path" :to="path"
          ><component :is="icon" :size="17" />{{ label }}</router-link
        >
      </section>
    </nav>
    <div class="account-content"><router-view /></div>
  </div>
</template>
