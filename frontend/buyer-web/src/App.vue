<template>
  <router-view v-if="isLogin" />
  <el-container v-else class="layout" :class="{market: route.path==='/'}">
    <StoreHeader v-if="route.path==='/'" :cart="cartCount" :unread="unreadCount" :token="token" :menus="[...accountNav,...activityNav]" @access="onToggleA11y" @logout="logout" />
    <el-header v-else class="header" role="banner">
      <div class="header-inner">
        <div class="brand" @click="$router.push('/')">
          <span class="brand-mark" aria-hidden="true">H</span>
          <span class="brand-text">HonorCloudMall</span>
        </div>
        <div class="header-search" role="search">
          <el-input
            v-model="headerKeyword"
            placeholder="搜索商品"
            clearable
            size="default"
            class="header-search-input"
            aria-label="搜索商品"
            @keyup.enter="headerSearch"
          />
          <el-button type="primary" size="default" @click="headerSearch">搜索</el-button>
        </div>
        <nav class="nav-links" role="navigation" aria-label="主导航">
          <router-link
            v-for="item in primaryNav"
            :key="item.path"
            :to="item.path"
            class="nav-a"
            :class="{ on: navOn(item.path) }"
          >
            {{ item.label }}
            <em v-if="item.path === '/cart' && cartCount" class="nav-count" aria-label="购物车数量">{{ cartCount > 99 ? '99+' : cartCount }}</em>
          </router-link>
          <el-dropdown trigger="click" @command="goNav">
            <span class="nav-a nav-drop">活动</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item v-for="item in activityNav" :key="item.path" :command="item.path">
                  {{ item.label }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-dropdown trigger="click" @command="goNav">
            <span class="nav-a nav-drop">我的</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item v-for="item in accountNav" :key="item.path" :command="item.path">
                  {{ item.label }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </nav>
        <div class="header-actions">
          <template v-if="token">
            <el-badge :value="unreadCount" :hidden="!unreadCount" :max="99" class="icon-badge">
              <el-button round size="small" @click="router.push('/notifications')">消息</el-button>
            </el-badge>
            <el-button type="primary" plain round size="small" @click="goProfile">个人中心</el-button>
            <el-button type="danger" plain round size="small" @click="logout">退出</el-button>
          </template>
          <el-button v-else type="primary" round size="small" @click="$router.push('/login')">
            登录 / 注册
          </el-button>
        </div>
      </div>
    </el-header>
    <el-main class="main" role="main" id="main-content">
      <div class="page-wrap">
        <router-view />
      </div>
    </el-main>
    <el-footer class="footer" height="auto" role="contentinfo">
      <span>{{ route.path==='/' ? '荣耀云商城 · HonorCloudMall' : 'HonorCloudMall · 微服务商城课设演示' }}</span>
    </el-footer>
  </el-container>
  <div class="fab-stack" role="complementary" aria-label="快捷服务">
    <button type="button" class="fab-a11y" title="无障碍服务" aria-label="打开无障碍工具栏" @click="onToggleA11y">
      无障碍
    </button>
    <button
      v-if="!isLogin"
      type="button"
      class="fab-service"
      title="客户服务"
      aria-label="客户服务"
      @click="router.push('/service')"
    >
      客服
    </button>
  </div>
</template>

<script setup>
import StoreHeader from './components/StoreHeader.vue'
import './styles/store.css'
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { clearAuth } from './api'
import { toggleA11y } from './a11y'

const route = useRoute()
const router = useRouter()
const headerKeyword = ref('')
const cartCount = ref(0)
const unreadCount = ref(0)
let badgeTimer = null
const token = computed(() => route.path && localStorage.getItem('token'))
const isLogin = computed(() => route.path === '/login')
const primaryNav = [
  { path: '/', label: '首页' },
  { path: '/categories', label: '分类' },
  { path: '/shops', label: '店铺' },
  { path: '/cart', label: '购物车' },
  { path: '/orders', label: '订单' }
]
const activityNav = [
  { path: '/seckill', label: '秒杀' },
  { path: '/flash', label: '限时购' },
  { path: '/group-buy', label: '拼团' },
  { path: '/coupons', label: '领券' },
  { path: '/compare', label: '对比' },
  { path: '/innovation', label: '智慧服务' },
  { path: '/service', label: '客服' }
]
const accountNav = [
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
  { path: '/addresses', label: '地址' }
]

function navOn(path) {
  if (path === '/') return route.path === '/'
  return route.path === path || route.path.startsWith(`${path}/`)
}

function goNav(path) {
  router.push(path)
}

function goProfile() {
  router.push('/profile')
}

function logout() {
  clearAuth()
  router.push('/login')
}

function headerSearch() {
  const q = (headerKeyword.value || '').trim()
  if (!q) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  router.push({ path: '/search', query: { q } })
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
      http.get('/users/notifications')
    ])
    cartCount.value = Number(count) || 0
    unreadCount.value = (notes || []).filter((n) => n.readFlag === 0).length
  } catch {
    /* ignore */
  }
}

onMounted(() => {
  refreshBadges()
  badgeTimer = setInterval(refreshBadges, 30000)
})
onUnmounted(() => {
  if (badgeTimer) clearInterval(badgeTimer)
})
watch(() => route.path, refreshBadges)
</script>

<style scoped>
.layout {
  min-height: 100vh;
  background:
    radial-gradient(ellipse 90% 60% at 50% -10%, rgba(37, 99, 235, 0.09), transparent),
    radial-gradient(ellipse 60% 40% at 100% 0%, rgba(124, 58, 237, 0.06), transparent),
    var(--hc-bg);
}

.header {
  position: sticky;
  top: 0;
  z-index: 100;
  height: var(--hc-header-h) !important;
  padding: 0;
  background: rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid rgba(15, 23, 42, 0.06);
  box-shadow: 0 4px 24px rgba(15, 23, 42, 0.04);
}

.header-inner {
  max-width: 1320px;
  margin: 0 auto;
  height: 100%;
  padding: 0 20px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  flex-shrink: 0;
  margin-right: 8px;
}

.brand-mark {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #2563eb, #7c3aed);
  color: #fff;
  font-weight: 800;
  font-size: 18px;
  display: grid;
  place-items: center;
}

.brand-text {
  font-weight: 700;
  font-size: 17px;
  letter-spacing: -0.02em;
  color: var(--hc-text);
}

.header-search {
  display: flex;
  align-items: center;
  gap: 6px;
  flex: 0 1 220px;
  min-width: 0;
}
.header-search-input {
  flex: 1;
  min-width: 0;
}

.nav-links {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 2px;
  overflow-x: auto;
  scrollbar-width: none;
}
.nav-links::-webkit-scrollbar {
  display: none;
}
.nav-a {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 10px;
  border-radius: 8px;
  color: #475569;
  text-decoration: none;
  font-weight: 500;
  font-size: 14px;
  white-space: nowrap;
  line-height: 1.2;
}
.nav-a.on {
  color: var(--hc-primary);
  background: rgba(37, 99, 235, 0.08);
}
.nav-drop {
  cursor: pointer;
  outline: none;
}
.nav-drop::after {
  content: '';
  width: 0;
  height: 0;
  margin-left: 4px;
  border-left: 4px solid transparent;
  border-right: 4px solid transparent;
  border-top: 5px solid #94a3b8;
}
.nav-count {
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  border-radius: 999px;
  background: #ef4444;
  color: #fff;
  font-style: normal;
  font-size: 11px;
  line-height: 16px;
  text-align: center;
}

.header-actions {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: auto;
  padding-left: 8px;
}
.icon-badge :deep(.el-badge__content) {
  border: none;
}

.main {
  padding: 24px 20px 40px;
}

.page-wrap {
  max-width: 1320px;
  margin: 0 auto;
}

.footer {
  text-align: center;
  padding: 20px;
  color: var(--hc-muted);
  font-size: 13px;
  background: transparent;
}

.fab-stack {
  position: fixed;
  right: 20px;
  bottom: 24px;
  z-index: 200;
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: flex-end;
}
.fab-a11y,
.fab-service {
  border: none;
  cursor: pointer;
  padding: 12px 16px;
  border-radius: 999px;
  color: #fff;
  font-weight: 700;
  font-size: 14px;
}
.fab-a11y {
  background: linear-gradient(135deg, #0f766e, #059669);
  box-shadow: 0 8px 28px rgba(5, 150, 105, 0.35);
}
.fab-service {
  background: linear-gradient(135deg, #2563eb, #7c3aed);
  box-shadow: 0 8px 28px rgba(37, 99, 235, 0.35);
}
.fab-a11y:hover,
.fab-service:hover {
  filter: brightness(1.05);
}
.fab-a11y:focus-visible,
.fab-service:focus-visible {
  outline: 3px solid #fbbf24;
  outline-offset: 3px;
}
</style>