<template>
  <el-container class="layout" v-if="showShell">
    <el-aside :width="`${sidebarW}px`" class="aside">
      <div class="logo">
        <span class="logo-mark">A</span>
        <span>Honor Admin</span>
      </div>
      <el-menu
        router
        :default-active="route.path"
        class="side-menu"
        background-color="transparent"
        text-color="#94a3b8"
        active-text-color="#ffffff"
      >
        <el-menu-item v-for="m in navMenus" :key="m.path" :index="m.path">{{ m.title }}</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container class="content-col">
      <el-header class="topbar" height="56px">
        <div class="topbar-title">{{ pageTitle }}</div>
        <el-button type="danger" plain size="small" @click="logout">退出登录</el-button>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
  <router-view v-else />
  <button type="button" class="fab-a11y" title="无障碍服务" aria-label="打开无障碍工具栏" @click="onToggleA11y">
    无障碍
  </button>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from './api'
import { toggleA11y } from './a11y'

const route = useRoute()
const router = useRouter()
const sidebarW = 220
const showShell = computed(() => route.path !== '/login')
const navMenus = ref([])

const pageTitle = computed(() => {
  const m = navMenus.value.find((x) => x.path === route.path)
  return m?.title || '管理后台'
})

onMounted(loadMenus)

async function loadMenus() {
  if (!localStorage.getItem('admin_token')) return
  try {
    navMenus.value = await http.get('/users/me/menus', { params: { scope: 'PLATFORM' } })
    localStorage.setItem('admin_menu_paths', JSON.stringify(navMenus.value.map((m) => m.path)))
  } catch {
    navMenus.value = []
  }
}

function logout() {
  localStorage.removeItem('admin_token')
  localStorage.removeItem('admin_refresh_token')
  localStorage.removeItem('admin_menu_paths')
  router.push('/login')
}

function onToggleA11y() {
  const on = toggleA11y()
  ElMessage.success(on ? '无障碍工具栏已开启' : '无障碍工具栏已关闭')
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
  padding-bottom: 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 18px;
  font-weight: 700;
  color: #fff;
  font-size: 16px;
}

.logo-mark {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: linear-gradient(135deg, #3b82f6, #6366f1);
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

.content-col {
  min-width: 0;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: var(--hc-surface);
  border-bottom: 1px solid #e2e8f0;
}

.topbar-title {
  font-weight: 600;
  font-size: 16px;
}

.main {
  padding: 24px;
  background:
    radial-gradient(ellipse 70% 50% at 100% 0%, rgba(59, 130, 246, 0.06), transparent),
    var(--hc-bg);
  min-height: calc(100vh - 56px);
}

.fab-a11y {
  position: fixed;
  right: 20px;
  bottom: 24px;
  z-index: 200;
  border: none;
  cursor: pointer;
  padding: 12px 16px;
  border-radius: 999px;
  background: linear-gradient(135deg, #0f766e, #059669);
  color: #fff;
  font-weight: 700;
  font-size: 14px;
  box-shadow: 0 8px 28px rgba(5, 150, 105, 0.35);
}
.fab-a11y:hover {
  filter: brightness(1.05);
}
.fab-a11y:focus-visible {
  outline: 3px solid #fbbf24;
  outline-offset: 3px;
}
</style>