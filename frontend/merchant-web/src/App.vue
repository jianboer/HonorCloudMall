<template>
  <el-container class="layout" v-if="showShell">
    <el-aside :width="`${sidebarW}px`" class="aside">
      <div class="logo">
        <span class="logo-mark">M</span>
        <span>商家中心</span>
      </div>
      <el-menu
        router
        :default-active="route.path"
        class="side-menu"
        background-color="transparent"
        text-color="#99f6e4"
        active-text-color="#ffffff"
      >
        <el-menu-item index="/">我的店铺</el-menu-item>
        <el-menu-item index="/products">本店商品</el-menu-item>
        <el-menu-item index="/orders">本店订单</el-menu-item>
        <el-menu-item index="/banners">店铺轮播</el-menu-item>
        <el-menu-item index="/hot">店铺热搜</el-menu-item>
        <el-menu-item index="/reviews">评价回复</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container class="content-col">
      <el-header class="topbar" height="56px">
        <div class="topbar-title">{{ pageTitle }}</div>
        <el-button type="danger" plain size="small" @click="logout">退出</el-button>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
  <router-view v-else />
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const sidebarW = 220
const showShell = computed(() => route.path !== '/login')

const titles = {
  '/': '店铺概览',
  '/products': '本店商品',
  '/orders': '本店订单',
  '/banners': '店铺轮播',
  '/hot': '店铺热搜',
  '/reviews': '评价回复'
}

const pageTitle = computed(() => titles[route.path] || '商家中心')

function logout() {
  localStorage.removeItem('merchant_token')
  localStorage.removeItem('merchant_refresh_token')
  router.push('/login')
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
  background: var(--hc-bg);
}

.aside {
  background: var(--hc-sidebar);
  min-height: 100vh;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 18px;
  font-weight: 700;
  color: #fff;
}

.logo-mark {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: linear-gradient(135deg, #14b8a6, #0d9488);
  display: grid;
  place-items: center;
  font-size: 14px;
}

.side-menu {
  border-right: none !important;
  padding: 0 10px;
}

.side-menu :deep(.el-menu-item) {
  border-radius: 8px;
  margin-bottom: 4px;
  height: 44px;
}

.side-menu :deep(.el-menu-item:hover) {
  background: var(--hc-sidebar-hover) !important;
}

.side-menu :deep(.el-menu-item.is-active) {
  background: var(--hc-sidebar-active) !important;
  font-weight: 600;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: var(--hc-surface);
  border-bottom: 1px solid #ccfbf1;
}

.topbar-title {
  font-weight: 600;
}

.main {
  padding: 24px;
  background:
    radial-gradient(ellipse 70% 50% at 0% 0%, rgba(20, 184, 166, 0.08), transparent),
    var(--hc-bg);
  min-height: calc(100vh - 56px);
}
</style>