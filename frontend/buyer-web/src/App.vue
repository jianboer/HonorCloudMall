<template>
  <template v-if="isLogin"
    ><router-view /><button class="login-access" @click="onToggleA11y">
      无障碍
    </button></template
  >
  <div v-else class="store-layout" :class="{ 'is-home': route.path === '/' }">
    <a class="skip-main" href="#main-content">跳到主要内容</a>
    <div class="market">
      <StoreHeader
        :cart="cartCount"
        :unread="unreadCount"
        :token="token"
        :menus="[...accountNav, ...activityNav]"
        @access="onToggleA11y"
        @logout="logout"
      />
    </div>
    <main
      id="main-content"
      tabindex="-1"
      class="store-main"
      :class="{ market: route.path === '/' }"
    >
      <router-view
        :key="route.path.startsWith('/products/') ? route.path : undefined"
      />
    </main>
    <StoreFooter @access="onToggleA11y" />
  </div>
</template>

<script setup>
import StoreHeader from './components/StoreHeader.vue'
import './styles/store.css'
import StoreFooter from './components/StoreFooter.vue'
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { clearAuth } from './api'
import { toggleA11y } from './a11y'

const route = useRoute()
const router = useRouter()

const cartCount = ref(0)
const unreadCount = ref(0)
let badgeTimer = null
const token = computed(() => route.path && localStorage.getItem('token'))
const isLogin = computed(() => route.path === '/login')
const activityNav = [
  { path: '/seckill', label: '秒杀' },
  { path: '/flash', label: '限时购' },
  { path: '/group-buy', label: '拼团' },
  { path: '/coupons', label: '领券' },
  { path: '/compare', label: '对比' },
  { path: '/innovation', label: '智慧服务' },
  { path: '/service', label: '客服' },
]
const accountNav = [
  { path: '/shop-follows', label: '关注店铺' },
  { path: '/product-alerts', label: '商品提醒' },
  { path: '/points-mall', label: '积分商城' },
  { path: '/profile', label: '个人中心' },
  { path: '/member', label: '会员' },
  { path: '/wallet', label: '钱包' },
  { path: '/invoices', label: '发票' },
  { path: '/favorites', label: '收藏' },
  { path: '/brand-follows', label: '品牌' },
  { path: '/footprints', label: '足迹' },
  { path: '/aftersales', label: '售后' },
  { path: '/consults', label: '订单客服' },
  { path: '/notifications', label: '消息' },
  { path: '/addresses', label: '地址' },
]

function logout() {
  clearAuth()
  router.push('/login')
}

function onToggleA11y() {
  const on = toggleA11y()
  ElMessage.success(on ? '无障碍工具栏已开启' : '无障碍工具栏已关闭')
}

async function refreshBadges() {
  if (!localStorage.getItem('token')) {
    cartCount.value = 0
    unreadCount.value = 0
    return
  }
  try {
    const [count, notes] = await Promise.all([
      http.get('/trade/cart/count'),
      http.get('/users/notifications'),
    ])
    cartCount.value = Number(count) || 0
    unreadCount.value = (notes || []).filter((n) => n.readFlag === 0).length
  } catch {
    /* ignore */
  }
}

function syncUnread(event) {
  unreadCount.value = event.detail
}

onMounted(() => {
  window.addEventListener('mall-unread', syncUnread)
  refreshBadges()
  window.addEventListener('mall-cart-updated', refreshBadges)
  badgeTimer = setInterval(refreshBadges, 30000)
})
onUnmounted(() => {
  window.removeEventListener('mall-unread', syncUnread)
  window.removeEventListener('mall-cart-updated', refreshBadges)
  if (badgeTimer) clearInterval(badgeTimer)
})
watch(() => route.path, refreshBadges)
</script>
<style>
.skip-main {
  position: fixed;
  left: 12px;
  top: -120px;
  z-index: 5000;
  background: white;
  color: #923400;
  padding: 12px;
}
.skip-main:focus {
  top: 12px;
}
body :is(button, a, input, textarea, select, [tabindex]):focus-visible {
  outline: 3px solid #ad4600;
  outline-offset: 3px;
}
@media (prefers-reduced-motion: reduce) {
  *,
  *::before,
  *::after {
    animation-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
    transition-duration: 0.01ms !important;
    scroll-behavior: auto !important;
  }
}
</style>
