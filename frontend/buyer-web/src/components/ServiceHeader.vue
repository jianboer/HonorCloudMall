<template>
  <header class="service-head">
    <div>
      <h1>{{ title }}</h1>
      <p>{{ subtitle }}</p>
    </div>
    <nav aria-label="买家服务">
      <RouterLink
        v-for="[path, label, icon] in links"
        :key="path"
        :to="path"
        :class="{
          selected: $route.path === path || $route.path.startsWith(path + '/'),
        }"
        ><component :is="icon" :size="17" />{{ label }}</RouterLink
      >
    </nav>
  </header>
</template>
<script setup>
import {
  Headphones,
  MessagesSquare,
  PackageCheck,
  Cake,
  Sparkles,
} from '@lucide/vue'
import '../styles/services.css'
defineProps({ title: String, subtitle: String })
const links = [
  ['/service', '帮助中心', Headphones],
  ['/consults', '订单客服', MessagesSquare],
  ['/aftersales', '我的售后', PackageCheck],
  ['/birthday-calendar', '生日日历', Cake],
  ['/innovation', '智慧服务', Sparkles],
]
</script>
