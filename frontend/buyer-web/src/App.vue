<template>
  <router-view v-if="isLogin" />
  <el-container v-else class="layout">
    <el-header class="header">
      <div class="header-inner">
        <div class="brand" @click="$router.push('/')">
          <span class="brand-mark">H</span>
          <span class="brand-text">HonorCloudMall</span>
        </div>
        <div class="header-search">
          <el-input
            v-model="headerKeyword"
            placeholder="搜索商品"
            clearable
            size="default"
            class="header-search-input"
            @keyup.enter="headerSearch"
          />
          <el-button type="primary" size="default" @click="headerSearch">搜索</el-button>
        </div>
        <el-menu
          mode="horizontal"
          :ellipsis="false"
          router
          class="nav-menu"
          :default-active="activePath"
          background-color="transparent"
        >
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/categories">分类</el-menu-item>
          <el-menu-item index="/shops">店铺</el-menu-item>
          <el-menu-item index="/cart">购物车</el-menu-item>
          <el-menu-item index="/orders">订单</el-menu-item>
          <el-menu-item index="/seckill">秒杀</el-menu-item>
          <el-menu-item index="/group-buy">拼团</el-menu-item>
          <el-menu-item index="/coupons">领券</el-menu-item>
          <el-menu-item index="/compare">对比</el-menu-item>
          <el-menu-item index="/service">客服</el-menu-item>
          <el-menu-item index="/innovation">智慧服务</el-menu-item>
          <el-sub-menu index="more">
            <template #title>更多</template>
            <el-menu-item index="/member">会员</el-menu-item>
            <el-menu-item index="/invoices">发票</el-menu-item>
            <el-menu-item index="/wallet">钱包</el-menu-item>
            <el-menu-item index="/favorites">收藏</el-menu-item>
            <el-menu-item index="/brand-follows">品牌</el-menu-item>
            <el-menu-item index="/footprints">足迹</el-menu-item>
            <el-menu-item index="/aftersales">售后</el-menu-item>
            <el-menu-item index="/notifications">消息</el-menu-item>
            <el-menu-item index="/addresses">地址</el-menu-item>
          </el-sub-menu>
        </el-menu>
        <div class="header-actions">
          <template v-if="token">
            <el-badge :value="cartCount" :hidden="!cartCount" :max="99" class="icon-badge">
              <el-button round size="small" @click="router.push('/cart')">购物车</el-button>
            </el-badge>
            <el-badge :value="unreadCount" :hidden="!unreadCount" :max="99" class="icon-badge">
              <el-button round size="small" @click="router.push('/notifications')">消息</el-button>
            </el-badge>
            <el-button type="primary" plain round size="small" @click="goProfile">个人中心</el-button>
            <el-button type="danger" plain round size="small" @click="logout">退出登录</el-button>
          </template>
          <el-button v-else type="primary" round size="small" @click="$router.push('/login')">
            登录 / 注册
          </el-button>
        </div>
      </div>
    </el-header>
    <el-main class="main">
      <div class="page-wrap">
        <router-view />
      </div>
    </el-main>
    <el-footer class="footer" height="auto">
      <span>HonorCloudMall · 微服务商城课设演示</span>
    </el-footer>
    <button type="button" class="fab-service" title="客户服务" @click="router.push('/service')">客服</button>
  </el-container>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from './api'

const route = useRoute()
const router = useRouter()
const headerKeyword = ref('')
const cartCount = ref(0)
const unreadCount = ref(0)
let badgeTimer = null
const token = computed(() => localStorage.getItem('token'))
const activePath = computed(() => route.path)
const isLogin = computed(() => route.path === '/login')

function goProfile() {
  router.push('/profile')
}

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('refresh_token')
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

.nav-menu {
  flex: 1;
  min-width: 0;
  max-width: calc(100% - 380px);
  border-bottom: none !important;
}

.nav-menu :deep(.el-sub-menu .el-sub-menu__title) {
  padding-right: 28px !important;
}

.nav-menu :deep(.el-menu-item),
.nav-menu :deep(.el-sub-menu__title) {
  font-weight: 500;
  color: #475569 !important;
  border-bottom: 2px solid transparent !important;
}

.nav-menu :deep(.el-menu-item.is-active) {
  color: var(--hc-primary) !important;
  border-bottom-color: var(--hc-primary) !important;
  background: transparent !important;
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

.fab-service {
  position: fixed;
  right: 20px;
  bottom: 24px;
  z-index: 200;
  border: none;
  cursor: pointer;
  padding: 12px 16px;
  border-radius: 999px;
  background: linear-gradient(135deg, #2563eb, #7c3aed);
  color: #fff;
  font-weight: 700;
  font-size: 14px;
  box-shadow: 0 8px 28px rgba(37, 99, 235, 0.35);
}
.fab-service:hover {
  filter: brightness(1.05);
}
</style>