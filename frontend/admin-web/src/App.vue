<template>
  <template v-if="route.path === '/login'">
    <RouterView /><button class="control login-access" @click="access">
      <Accessibility />无障碍
    </button>
  </template>
  <div v-else class="console" :class="{ compact }">
    <a class="skip" href="#content">跳到主要内容</a>
    <component
      :is="narrow ? 'dialog' : 'aside'"
      ref="sidebar"
      aria-label="管理端导航"
      @close="navOpen = false"
      @click="onSidebarClick"
    >
      <div class="brand">
        <img src="/cloud.svg" alt="" width="40" />
        <div>荣耀云商城<small>管理控制台</small></div>
        <button
          class="control"
          v-if="narrow"
          aria-label="关闭导航"
          @click="closeNav"
        >
          <X />
        </button>
      </div>
      <nav id="navigation" aria-label="管理端主菜单">
        <RouterLink
          to="/"
          v-if="allowed.includes('/')"
          aria-label="工作台"
          title="工作台"
          ><LayoutDashboard /><span>工作台</span></RouterLink
        >
        <template v-for="g in groups" :key="g.name">
          <button
            v-if="!compact"
            :aria-expanded="opened.has(g.name)"
            @click="toggleGroup(g.name)"
            :class="{ parent: currentGroup === g.name }"
          >
            <component :is="g.icon" />{{ g.name }}<ChevronDown class="arrow" />
          </button>
          <div class="children" v-if="compact || opened.has(g.name)">
            <RouterLink
              v-for="m in g.items"
              :key="m.path"
              :to="m.path"
              :title="m.title"
              :aria-label="m.title"
              ><component v-if="compact" :is="m.icon" /><span>{{
                m.title
              }}</span></RouterLink
            >
          </div></template
        >
      </nav>
    </component>
    <div class="body">
      <header class="topline">
        <button
          class="control"
          :aria-label="expanded ? '折叠导航' : '展开导航'"
          aria-controls="navigation"
          :aria-expanded="expanded"
          @click="toggle"
        >
          <Menu />
        </button>
        <div class="crumb" aria-live="polite">
          <span>{{ currentGroup || '工作台' }}　/　</span><b>{{ title }}</b>
        </div>
        <button class="control access" @click="access" aria-label="无障碍服务">
          <Accessibility /><span>无障碍</span>
        </button>
        <el-dropdown trigger="click" @command="logout">
          <button class="control account" aria-label="平台管理员菜单">
            <i><UserRound /></i><span>平台管理员</span
            ><ChevronDown :size="16" />
          </button>
          <template #dropdown
            ><el-dropdown-menu
              ><el-dropdown-item command="logout"
                ><LogOut :size="16" />　退出登录</el-dropdown-item
              ></el-dropdown-menu
            ></template
          ></el-dropdown
        >
      </header>
      <main id="content" tabindex="-1" :aria-label="title">
        <el-skeleton v-if="loading" :rows="8" animated />
        <el-empty
          v-else-if="!allowed.includes(route.path)"
          :description="error || '当前账号没有可用菜单，请联系管理员'"
          ><el-button type="primary" @click="load"
            >重新加载</el-button
          ></el-empty
        >
        <RouterView v-else />
      </main>
    </div>
  </div>
</template>
<script setup>
import { computed, onUnmounted, provide, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ElMessage,
  ElButton,
  ElDropdown,
  ElDropdownItem,
  ElDropdownMenu,
  ElEmpty,
  ElSkeleton,
} from 'element-plus'
import {
  Menu,
  X,
  LayoutDashboard,
  ShoppingBag,
  Package,
  Tags,
  ClipboardCheck,
  Boxes,
  CreditCard,
  Truck,
  ReceiptText,
  Megaphone,
  Ticket,
  Radio,
  Users,
  UserRound,
  ShieldCheck,
  Headset,
  PackageCheck,
  MessagesSquare,
  Settings,
  Activity,
  ScrollText,
  ChevronDown,
  Accessibility,
  LogOut,
} from '@lucide/vue'
import http from './api'
import { toggleA11y } from './a11y'
import './styles/console.css'
const route = useRoute(),
  router = useRouter()
const sections = [
  [
    '商品中心',
    ShoppingBag,
    [
      ['/products', '商品管理', Package],
      ['/catalog', '商品目录', Tags],
      ['/audit', '商品审核', ClipboardCheck],
      ['/inventory', '库存管理', Boxes],
    ],
  ],
  [
    '交易中心',
    CreditCard,
    [
      ['/orders', '订单管理', Truck],
      ['/invoices', '发票管理', ReceiptText],
    ],
  ],
  [
    '营销中心',
    Megaphone,
    [
      ['/promotions', '营销活动', Ticket],
      ['/broadcast', '全员通知', Radio],
    ],
  ],
  [
    '用户中心',
    Users,
    [
      ['/users', '用户管理', UserRound],
      ['/rbac', '角色权限', ShieldCheck],
    ],
  ],
  [
    '客户服务',
    Headset,
    [
      ['/aftersale', '售后管理', PackageCheck],
      ['/consult', '订单客服', MessagesSquare],
    ],
  ],
  [
    '系统管理',
    Settings,
    [
      ['/outbox', '异常任务', Activity],
      ['/audit-logs', '操作审计', ScrollText],
    ],
  ],
]
const allowed = ref([]),
  loading = ref(false),
  error = ref('')
provide('adminPaths', allowed)
const groups = computed(() =>
  sections
    .map(([name, icon, links]) => ({
      name,
      icon,
      items: links
        .filter(([path]) => allowed.value.includes(path))
        .map(([path, title, icon]) => ({ path, title, icon })),
    }))
    .filter((g) => g.items.length),
)
const active = computed(() =>
  groups.value.find((g) => g.items.some((m) => m.path === route.path)),
)
const currentGroup = computed(() => active.value?.name)
const title = computed(() =>
  route.path === '/login'
    ? '管理员登录'
    : active.value?.items.find((m) => m.path === route.path)?.title ||
      '平台概览',
)
const media = window.matchMedia('(max-width: 850px)')
const narrow = ref(media.matches)
const sidebar = ref(null)
const navOpen = ref(false)
const collapsed = ref(localStorage.getItem('admin_compact') === '1')
const compact = computed(() => !narrow.value && collapsed.value)
const expanded = computed(() => (narrow.value ? navOpen.value : !compact.value))
const opened = ref(new Set(['商品中心']))
function closeNav() {
  if (sidebar.value?.open) sidebar.value.close()
  navOpen.value = false
}
function syncLayout() {
  closeNav()
  narrow.value = media.matches
}
media.addEventListener('change', syncLayout)
onUnmounted(() => media.removeEventListener('change', syncLayout))
function onSidebarClick(event) {
  if (!narrow.value) return
  if (
    event.target.closest('a') ||
    (event.target === sidebar.value &&
      event.clientX >= sidebar.value.getBoundingClientRect().right)
  )
    closeNav()
}
function toggle() {
  if (narrow.value) {
    if (navOpen.value) return closeNav()
    sidebar.value.showModal()
    navOpen.value = true
  } else {
    collapsed.value = !collapsed.value
    localStorage.setItem('admin_compact', collapsed.value ? '1' : '0')
  }
  if (!compact.value && currentGroup.value) opened.value.add(currentGroup.value)
}
function toggleGroup(name) {
  if (opened.value.has(name)) opened.value.delete(name)
  else opened.value.add(name)
}
watch(title, (v) => (document.title = v + ' · 荣耀云商城管理控制台'), {
  immediate: true,
})
watch(currentGroup, (name) => {
  if (name) opened.value.add(name)
})
let version = 0
watch(
  () => route.path,
  (path, prev) => {
    closeNav()
    if (path === '/login') {
      version++
      allowed.value = []
      loading.value = false
      error.value = ''
      return
    }
    if (!prev || prev === '/login') load()
    window.scrollTo(0, 0)
  },
  { immediate: true },
)
async function load() {
  if (!localStorage.getItem('admin_token')) return
  const request = ++version
  loading.value = true
  error.value = ''
  try {
    const menus = await http.get('/users/me/menus', {
      params: { scope: 'PLATFORM' },
    })
    if (version !== request) return
    const valid = new Set([
      '/',
      ...sections.flatMap(([, , links]) => links.map(([path]) => path)),
    ])
    allowed.value = (menus || [])
      .map((m) => m.path)
      .filter((path) => valid.has(path))
    localStorage.setItem('admin_menu_paths', JSON.stringify(allowed.value))
    if (allowed.value.length && !allowed.value.includes(route.path))
      await router.replace(allowed.value[0])
  } catch (e) {
    if (version !== request) return
    error.value = e.message || '菜单加载失败'
    if (!localStorage.getItem('admin_token')) logout()
  } finally {
    if (version === request) loading.value = false
  }
}
function logout() {
  for (const key of ['admin_token', 'admin_refresh_token', 'admin_menu_paths'])
    localStorage.removeItem(key)
  router.replace('/login')
}
function access() {
  ElMessage.success(toggleA11y() ? '无障碍工具栏已开启' : '无障碍工具栏已关闭')
}
</script>
