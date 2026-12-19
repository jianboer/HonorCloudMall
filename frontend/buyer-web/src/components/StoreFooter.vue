<script setup>
import {
  Truck,
  MessagesSquare,
  Gift,
  RotateCcw,
  Headset,
  Accessibility,
  ArrowUp,
  ShoppingCart,
} from '@lucide/vue'
import { ref, onMounted, onUnmounted } from 'vue'
defineEmits(['access'])
const links = [
  [Truck, '订单物流', '跟踪配送进度', '/orders'],
  [RotateCcw, '售后服务', '查询退款与退换进度', '/aftersales'],
  [Gift, '生日送礼', '为重要的人挑选礼物', '/birthday-calendar'],
  [MessagesSquare, '在线客服', '咨询商品和订单', '/service'],
]
const scrolled = ref(false)
function update() {
  scrolled.value = window.scrollY > 320
}
function top() {
  window.scrollTo({
    top: 0,
    behavior: matchMedia('(prefers-reduced-motion: reduce)').matches
      ? 'instant'
      : 'smooth',
  })
}
onMounted(() => {
  update()
  window.addEventListener('scroll', update, { passive: true })
})
onUnmounted(() => window.removeEventListener('scroll', update))
</script>
<template>
  <footer class="store-footer">
    <nav aria-label="商城服务">
      <router-link
        v-for="[icon, title, subtitle, path] in links"
        :key="path"
        :to="path"
        ><component :is="icon" /><span
          >{{ title }}<small>{{ subtitle }}</small></span
        ></router-link
      >
    </nav>
    <div class="signature">
      <img src="/store/cloud.svg" alt="" />荣耀云商城
      <span>HonorCloudMall</span>
    </div>
  </footer>
  <aside class="store-tools" aria-label="快捷工具">
    <router-link to="/cart"><ShoppingCart />购物车</router-link>
    <router-link to="/service"><Headset />客服</router-link>
    <button @click="$emit('access')" aria-label="打开无障碍工具栏">
      <Accessibility />无障碍
    </button>
    <button v-show="scrolled" @click="top"><ArrowUp />顶部</button>
  </aside>
</template>
<style scoped>
.store-footer {
  background: #fff;
  border-top: 1px solid #f0e6dd;
  padding: 28px 6% 18px;
}
nav {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  max-width: 1250px;
  margin: auto;
}
nav a,
.signature {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  text-decoration: none;
  color: var(--hc-text);
  font-size: 16px;
  font-weight: 600;
}
nav a + a {
  border-left: 1px solid #f2eae4;
}
nav svg {
  width: 32px;
  height: 32px;
  color: var(--orange);
  stroke-width: 1.6;
}
small {
  display: block;
  color: var(--hc-muted);
  font-size: 13px;
  font-weight: 400;
  margin-top: 5px;
}
.signature {
  font-size: 14px;
  color: #75665e;
  gap: 7px;
  margin-top: 26px;
}
.signature img {
  width: 24px;
}
.signature span {
  font-size: 12px;
  font-weight: 400;
}
.store-tools {
  position: fixed;
  z-index: 190;
  right: 6px;
  top: 54%;
  transform: translateY(-50%);
  background: #fff;
  border: 1px solid #f2e4da;
  border-radius: 13px;
  padding: 3px;
  box-shadow: var(--hc-shadow);
}
.store-tools a,
.store-tools button {
  font: inherit;
  font-size: 12px;
  text-decoration: none;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 4px;
  background: none;
  color: #53463e;
  border: 0;
  cursor: pointer;
  width: 48px;
  min-height: 56px;
  border-radius: 9px;
}
.store-tools svg {
  width: 21px;
  height: 21px;
  stroke-width: 1.7;
}
.store-tools :is(a, button):hover {
  background: var(--hc-primary-soft);
  color: var(--hc-primary-dark);
}
nav a:hover {
  color: var(--hc-primary-dark);
}
@media (max-width: 1050px) {
  .store-tools {
    position: static;
    display: flex;
    justify-content: center;
    transform: none;
    gap: 24px;
    border: none;
    border-radius: 0;
  }
}
</style>
