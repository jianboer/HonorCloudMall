<template>
  <template v-if="route.path === '/login'">
    <router-view />
    <button class="tool login-access" aria-label="无障碍服务" @click="access">
      <View :size="18" />无障碍
    </button>
  </template>
  <div v-else class="shell" :class="{ compact }">
    <a class="skip" href="#workspace">跳到主要内容</a>
    <aside>
      <div class="brand" aria-label="荣耀云商城 商家中心">
        <svg aria-hidden="true" width="38" viewBox="0 0 68 54">
          <path
            fill="currentColor"
            d="M18 51a17 17 0 0 1-3-34 20 20 0 0 1 39 2 16 16 0 0 1-2 32Z"
          />
          <path fill="white" d="M20 26h28l3 25H17z" />
          <path
            d="M27 31c0 11 14 11 14 0"
            fill="none"
            stroke="currentColor"
            stroke-width="4"
          />
        </svg>
        <div class="caption">荣耀云商城<small>商家中心</small></div>
      </div>
      <nav id="merchant-nav" aria-label="商家导航">
        <router-link
          v-for="m in menus"
          :key="m.path"
          :to="m.path"
          :aria-label="m.title"
          :title="m.title"
        >
          <el-icon><component :is="icons[m.path] || Menu" /></el-icon
          ><span class="caption">{{ m.title }}</span>
        </router-link>
      </nav>
      <button
        class="tool access"
        @click="access"
        title="无障碍服务"
        aria-label="无障碍服务"
      >
        <el-icon><View /></el-icon><span class="caption">无障碍服务</span>
      </button>
    </aside>
    <div class="work">
      <header>
        <button
          class="tool toggle"
          aria-controls="merchant-nav"
          :aria-expanded="!compact"
          :aria-label="compact ? '展开导航' : '收起导航'"
          @click="toggle"
        >
          <el-icon><Expand v-if="compact" /><Fold v-else /></el-icon>
        </button>
        <div class="crumb" aria-live="polite">
          <span>商家中心　/　</span><strong>{{ title }}</strong>
        </div>
        <div class="shops">
          <el-select
            v-if="shops.length"
            aria-label="切换店铺"
            :model-value="shopId"
            :disabled="loading"
            filterable
            @change="selectShop"
          >
            <template #prefix
              ><el-icon><Shop /></el-icon
            ></template>
            <el-option
              v-for="s in shops"
              :key="s.id"
              :value="s.id"
              :label="
                s.name + '（' + (s.status === 1 ? '已上线' : '未上线') + '）'
              "
            />
          </el-select>
          <button
            class="tool"
            title="刷新店铺"
            aria-label="刷新店铺"
            :disabled="loading"
            @click="refresh"
          >
            <el-icon :class="{ 'is-loading': loading }"><Refresh /></el-icon>
          </button>
        </div>
        <button
          class="tool exit"
          @click="logout"
          aria-label="退出登录"
          title="退出登录"
        >
          <el-icon><SwitchButton /></el-icon><span>退出</span>
        </button>
      </header>
      <main
        id="workspace"
        tabindex="-1"
        :aria-label="title"
        :aria-busy="loading"
      >
        <el-skeleton v-if="loading && !ready" animated :rows="6" />
        <el-empty
          v-else-if="!ready"
          :description="error || '暂无可用店铺，请联系管理员绑定店铺'"
          ><el-button type="primary" @click="refresh"
            >重新加载</el-button
          ></el-empty
        >
        <router-view v-else :key="shopId" />
      </main>
    </div>
  </div>
</template>
<script setup>
import { computed, ref, watch, nextTick, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  LayoutDashboard as Grid,
  Package as Goods,
  ClipboardList as Document,
  Images as Picture,
  MessageCircle as ChatDotRound,
  TrendingUp as TrendCharts,
  Menu,
  Accessibility as View,
  PanelLeftClose as Fold,
  PanelLeftOpen as Expand,
  Store as Shop,
  RefreshCw as Refresh,
  LogOut as SwitchButton,
} from '@lucide/vue'
import http, { getMerchantShopId, setMerchantShopId } from './api'
import { toggleA11y } from './a11y'
import './styles/shell.css'
const icons = {
  '/': Grid,
  '/products': Goods,
  '/orders': Document,
  '/banners': Picture,
  '/reviews': ChatDotRound,
  '/hot': TrendCharts,
}
const route = useRoute(),
  router = useRouter()
const menus = ref([]),
  shops = ref([]),
  shopId = ref(null),
  loading = ref(false),
  error = ref('')
const active = computed(() => menus.value.find((m) => m.path === route.path))
const ready = computed(() => !!active.value && !!shopId.value)
const title = computed(() =>
  route.path === '/login' ? '商家登录' : active.value?.title || '工作台',
)
watch(
  () => route.path,
  async (path, prev) => {
    if (!prev || path === '/login') return
    await nextTick()
    document.getElementById('workspace')?.focus({ preventScroll: true })
    window.scrollTo(0, 0)
  },
)
function expired() {
  if (route.path !== '/login')
    router.replace({ path: '/login', query: { next: route.fullPath } })
}
onMounted(() => window.addEventListener('merchant-session-expired', expired))
onUnmounted(() =>
  window.removeEventListener('merchant-session-expired', expired),
)
const compact = ref(localStorage.getItem('merchant_compact') === '1')
function toggle() {
  compact.value = !compact.value
  localStorage.setItem('merchant_compact', compact.value ? '1' : '0')
}
function selectShop(id) {
  setMerchantShopId(id)
  shopId.value = id
}
let sequence = 0
watch(
  () => route.path,
  (path, prev) => {
    if (path === '/login') {
      sequence++
      menus.value = []
      shops.value = []
      shopId.value = null
      loading.value = false
    } else if (!prev || prev === '/login' || !menus.value.length) refresh()
  },
  { immediate: true },
)
watch(
  title,
  (t) => {
    document.title = t + ' · 荣耀云商城商家中心'
  },
  { immediate: true },
)
async function refresh() {
  if (!localStorage.getItem('merchant_token') || loading.value) return
  const request = ++sequence
  loading.value = true
  error.value = ''
  try {
    const [items, list] = await Promise.all([
      http.get('/users/me/menus', { params: { scope: 'MERCHANT' } }),
      http.get('/merchant/shops'),
    ])
    if (request !== sequence) return
    menus.value = (items || []).filter(
      (m) =>
        m.path !== '/login' &&
        router.getRoutes().some((r) => r.path === m.path),
    )
    localStorage.setItem(
      'merchant_menu_paths',
      JSON.stringify(menus.value.map((m) => m.path)),
    )
    shops.value = (list || []).map((s) => ({
      ...s,
      id: Number(s.id),
      status: Number(s.status ?? 1),
    }))
    const saved = getMerchantShopId()
    selectShop(
      shops.value.find((s) => s.id === saved)?.id ?? shops.value[0]?.id ?? null,
    )
    if (!menus.value.length)
      error.value = '当前账号暂无商家菜单权限，请联系管理员'
    else if (!active.value) await router.replace(menus.value[0].path)
  } catch (e) {
    if (request !== sequence) return
    error.value = e.message || '店铺加载失败'
    if (!localStorage.getItem('merchant_token')) expired()
    else if (ready.value) ElMessage.error(error.value)
  } finally {
    if (sequence === request) loading.value = false
  }
}
function logout() {
  for (const key of [
    'merchant_token',
    'merchant_refresh_token',
    'merchant_menu_paths',
    'userId',
  ])
    localStorage.removeItem(key)
  setMerchantShopId(null)
  router.replace('/login')
}
function access() {
  ElMessage.success(toggleA11y() ? '无障碍工具栏已开启' : '无障碍工具栏已关闭')
}
</script>
