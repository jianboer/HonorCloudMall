<script setup>
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import {
  ShoppingCart,
  Search,
  Headset,
  Star,
  Bell,
  ClipboardList,
  Accessibility,
  Gift,
  Bot,
  Ticket,
  Zap,
  ChevronDown,
  Flame,
} from '@lucide/vue'
import http from '../api'
defineProps(['cart', 'unread', 'token', 'menus'])
defineEmits(['logout', 'access'])
const router = useRouter()
const term = ref('')
watch(
  () => router.currentRoute.value.query.q,
  (q) => {
    term.value = typeof q === 'string' ? q : ''
  },
  { immediate: true },
)
const hot = ref([])
const history = ref([])
http
  .get('/home/hot-keywords')
  .then((v) => (hot.value = v.map((x) => x.keyword)))
  .catch(() => {})
if (localStorage.getItem('token'))
  http
    .get('/products/search/history')
    .then((v) => (history.value = v))
    .catch(() => {})
function search(q) {
  if (q.trim()) router.push({ path: '/search', query: { q: q.trim() } })
}
</script>
<template>
  <header class="store-top">
    <div class="utility">
      <div class="bound">
        <span>欢迎来到荣耀云商城</span>
        <router-link to="/orders"><ClipboardList />我的订单</router-link>
        <router-link to="/favorites"><Star />收藏夹</router-link>
        <router-link to="/notifications"
          ><Bell />消息 {{ unread || '' }}</router-link
        >
        <router-link to="/service"><Headset />客服</router-link>
        <button @click="$emit('access')"><Accessibility />无障碍</button>
        <el-dropdown trigger="click" placement="bottom-end" @command="(p) => router.push(p)"
          ><button>我的商城<ChevronDown /></button
          ><template #dropdown
            ><el-dropdown-menu class="store-menu">
              <el-dropdown-item
                v-for="m in menus"
                :key="m.path"
                :command="m.path"
                >{{ m.label }}</el-dropdown-item
              >
            </el-dropdown-menu></template
          ></el-dropdown
        >
        <button v-if="token" @click="$emit('logout')">退出</button
        ><router-link v-else to="/login">登录 / 注册</router-link>
      </div>
    </div>
    <div class="bound mast">
      <router-link to="/" class="logo">
        <svg viewBox="0 0 68 54" fill="currentColor" aria-hidden="true">
          <path
            d="M18 51a17 17 0 0 1-3-34 20 20 0 0 1 39 2 16 16 0 0 1-2 32Z"
          />
          <path fill="white" d="M20 26h28l3 25H17z" />
          <path
            d="M27 31c0 11 14 11 14 0"
            fill="none"
            stroke="currentColor"
            stroke-width="4"
            stroke-linecap="round"
          />
        </svg>
        <strong>荣耀云商城<small>HonorCloudMall</small></strong></router-link
      >
      <div class="finder">
        <form role="search" @submit.prevent="search(term)">
          <Search /><input
            v-model="term"
            list="recent-terms"
            placeholder="搜索商品、品牌、店铺"
            aria-label="搜索商品"
          /><datalist id="recent-terms">
            <option
              v-for="h in history"
              :key="h.id"
              :value="h.keyword"
            /></datalist
          ><button>搜索</button>
        </form>
        <div class="hot">
          <Flame />热搜
          <button
            v-for="s in (hot.length
              ? hot
              : ['苹果礼盒', '手机', '电饭煲', '保温杯', '榨汁机', '键盘']
            ).slice(0, 7)"
            :key="s"
            @click="search(s)"
          >
            {{ s }}
          </button>
        </div>
      </div>
      <router-link class="basket" to="/cart"
        ><ShoppingCart />购物车<b v-if="cart">{{ cart }}</b></router-link
      >
    </div>
    <nav class="bound" aria-label="主导航">
      <router-link to="/">首页</router-link
      ><router-link to="/categories">商品分类</router-link
      ><router-link to="/seckill"><Zap />限时秒杀</router-link
      ><router-link to="/coupons"><Ticket />领券中心</router-link
      ><router-link to="/birthday-calendar"><Gift />生日送礼</router-link
      ><router-link to="/innovation?tab=ai"><Bot />智能导购</router-link
      ><router-link to="/shops">店铺</router-link>
    </nav>
  </header>
</template>
