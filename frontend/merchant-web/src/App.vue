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
        <el-menu-item v-for="m in navMenus" :key="m.path" :index="m.path">{{ m.title }}</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container class="content-col">
      <el-header class="topbar" height="56px">
        <div class="topbar-title">{{ pageTitle }}</div>
        <div class="topbar-right">
          <el-select
            v-if="shops.length"
            v-model="currentShopId"
            placeholder="切换店铺"
            size="small"
            filterable
            style="width:260px"
            @change="onShopChange"
          >
            <el-option
              v-for="s in shops"
              :key="s.id"
              :label="shopOptionLabel(s)"
              :value="s.id"
            />
          </el-select>
          <span v-else-if="loggedIn" class="shop-missing">{{ shopHint }}</span>
          <el-button v-if="loggedIn" size="small" :loading="shopsLoading" @click="loadShops">刷新店铺</el-button>
          <el-button type="danger" plain size="small" @click="logout">退出</el-button>
        </div>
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
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { getMerchantShopId, setMerchantShopId } from './api'
import { toggleA11y } from './a11y'

const route = useRoute()
const router = useRouter()
const sidebarW = 220
const showShell = computed(() => route.path !== '/login')
const loggedIn = computed(() => !!localStorage.getItem('merchant_token'))
const navMenus = ref([])
const shops = ref([])
const currentShopId = ref(null)
const shopsLoading = ref(false)
const shopHint = ref('未绑定店铺，请管理员在「商品目录→店铺」为你的账号指定店主')

const pageTitle = computed(() => {
  const m = navMenus.value.find((x) => x.path === route.path)
  return m?.title || '商家中心'
})

onMounted(async () => {
  await loadMenus()
  await loadShops()
})

watch(() => route.path, async (path) => {
  if (path === '/login' || !localStorage.getItem('merchant_token')) return
  if (!navMenus.value.length) await loadMenus()
  await loadShops()
})

async function loadMenus() {
  if (!localStorage.getItem('merchant_token')) return
  try {
    navMenus.value = await http.get('/users/me/menus', { params: { scope: 'MERCHANT' } })
    localStorage.setItem('merchant_menu_paths', JSON.stringify(navMenus.value.map((m) => m.path)))
  } catch {
    navMenus.value = []
  }
}

function shopOptionLabel(shop) {
  const state = shop.status === 1 ? '已上线' : '未上线'
  return `${shop.name}（${state}）`
}

async function loadShops() {
  if (!localStorage.getItem('merchant_token')) return
  shopsLoading.value = true
  try {
    const list = await http.get('/merchant/shops')
    shops.value = (list || []).map((s) => ({
      ...s,
      id: Number(s.id),
      status: s.status == null ? 1 : Number(s.status)
    }))
    const saved = getMerchantShopId()
    const pick = shops.value.find((s) => s.id === saved)?.id ?? shops.value[0]?.id ?? null
    const changed = pick !== currentShopId.value
    currentShopId.value = pick
    if (pick) {
      setMerchantShopId(pick)
      if (changed || !saved || Number(saved) !== Number(pick)) onShopChange(pick)
      shopHint.value = ''
    } else {
      setMerchantShopId(null)
      shopHint.value = '未绑定店铺：请管理员在平台「商品目录→店铺」把店主改成当前商家账号，并执行 migrate-v2.5.sql'
    }
  } catch (e) {
    shops.value = []
    currentShopId.value = null
    shopHint.value = e?.message || '店铺列表加载失败'
    ElMessage.error(shopHint.value)
  } finally {
    shopsLoading.value = false
  }
}

function onShopChange(id) {
  const sid = id == null ? null : Number(id)
  setMerchantShopId(sid)
  currentShopId.value = sid
  window.dispatchEvent(new CustomEvent('merchant-shop-changed', { detail: { shopId: sid } }))
}

function logout() {
  localStorage.removeItem('merchant_token')
  localStorage.removeItem('merchant_refresh_token')
  localStorage.removeItem('merchant_menu_paths')
  localStorage.removeItem('userId')
  setMerchantShopId(null)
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

.topbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.topbar-title {
  font-weight: 600;
}

.shop-missing {
  font-size: 12px;
  color: #b45309;
  max-width: 280px;
}

.main {
  padding: 24px;
  background:
    radial-gradient(ellipse 70% 50% at 0% 0%, rgba(20, 184, 166, 0.08), transparent),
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