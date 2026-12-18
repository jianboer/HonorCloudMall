<script setup>
import { computed, ref, onUnmounted } from 'vue'
import {
  Menu,
  Smartphone,
  Laptop,
  Headphones,
  Refrigerator,
  Armchair,
  Apple,
  CookingPot,
  ChevronRight,
  ClipboardList,
  Star,
  Ticket,
  Cake,
  UserRound,
  Flame,
  Zap,
  Heart,
  RefreshCw,
  ShoppingBag,
} from '@lucide/vue'
import StorePhoto from './StorePhoto.vue'
import http from '../api'
const props = defineProps([
  'products',
  'banners',
  'deals',
  'birthday',
  'recommended',
  'rules',
])
const categories = [
  [Smartphone, '手机数码', '手机'],
  [Laptop, '电脑办公', '键盘'],
  [Headphones, '影音耳机', '耳机'],
  [Refrigerator, '家用电器', '榨汁机'],
  [Armchair, '家居生活', '四件套'],
  [CookingPot, '厨房用具', '电饭煲'],
  [Apple, '生鲜水果', '苹果'],
  [ShoppingBag, '全部商品', ''],
]
const colors = [
  '#1684ff',
  '#9556da',
  '#f24b78',
  '#00a79d',
  '#f69a17',
  '#e9662b',
  '#50ab49',
  '#5980cd',
]
const signed = !!localStorage.getItem('token')
const user = ref({})
if (signed)
  http
    .get('/users/me')
    .then((v) => (user.value = v || {}))
    .catch(() => {})
const featured = computed(() =>
  props.products.find((p) => p.name.includes('红富士')),
)
const selection = computed(() => {
  const list = props.products
  const picks = [
    '键盘',
    '电饭煲',
    '耳机',
    '红富士',
    '保温杯',
    '家用榨汁机',
  ].map((k) => list.find((p) => p.name.includes(k)))
  return [...new Set([...picks, ...list].filter(Boolean))].slice(0, 6)
})
const offset = ref(0)
const choices = computed(() => {
  const list = [...props.recommended, ...props.products]
  const unique = [
    ...new Map(list.map((p) => [p.productId || p.id, p])).values(),
  ]
  const start = offset.value % unique.length
  return unique.slice(start).concat(unique.slice(0, start)).slice(0, 5)
})
const now = ref(Date.now())
const clock = setInterval(() => (now.value = Date.now()), 1000)
onUnmounted(() => clearInterval(clock))
const countdown = computed(() => {
  const deal = props.deals[0]
  const sec = Math.floor(
    (Date.parse(deal?.endTime || deal?.endAt) - now.value) / 1000,
  )
  if (!(sec > 0)) return ''
  return [Math.floor(sec / 3600), Math.floor(sec / 60) % 60, sec % 60]
    .map((n) => String(n).padStart(2, '0'))
    .join(' : ')
})
</script>
<template>
  <section class="showcase">
    <aside class="departments">
      <router-link to="/categories"><Menu />商品分类</router-link>
      <router-link
        v-for="([icon, label, q], i) in categories"
        :key="label"
        :to="q ? { path: '/search', query: { q } } : '/categories'"
        ><component :is="icon" :color="colors[i]" />{{ label }}<ChevronRight
      /></router-link>
    </aside>
    <el-carousel class="spot" height="100%" :autoplay="false" arrow="hover">
      <el-carousel-item
        ><router-link
          class="orchard"
          :to="featured ? '/products/' + featured.id : '/search?q=苹果'"
        >
          <h1>一口咬住脆甜</h1>
          <strong
            >{{ featured?.name || '鲜果礼盒' }}
            <span v-if="featured">¥{{ featured.minPrice }}</span></strong
          >
          <b>立即选购 <ChevronRight /></b></router-link
      ></el-carousel-item>
      <el-carousel-item
        v-for="b in banners.filter(
          (x) => x.imageUrl && !x.imageUrl.includes('placehold.co'),
        )"
        :key="b.id"
        ><img class="ad" :src="b.imageUrl" :alt="b.title"
      /></el-carousel-item>
      <el-carousel-item v-for="p in selection.slice(0, 2)" :key="'pick' + p.id"
        ><router-link class="pick" :to="'/products/' + p.id"
          ><div>
            <small>荣耀云商城 · 精选</small>
            <h2>{{ p.name }}</h2>
            <b>¥{{ p.minPrice }}　立即选购 →</b>
          </div>
          <StorePhoto :name="p.name" :url="p.coverUrl" /></router-link
      ></el-carousel-item>
    </el-carousel>
    <aside class="welcome">
      <router-link class="greeting" :to="signed ? '/profile' : '/login'"
        ><span><UserRound /></span>
        <div>
          <strong>{{
            signed
              ? '你好，' + (user.nickname || user.username || '会员')
              : '欢迎逛云商城'
          }}</strong
          ><small>{{ signed ? '个人中心' : '登录 / 注册' }} ›</small>
        </div></router-link
      >
      <div class="quick">
        <router-link to="/orders"><ClipboardList />我的订单</router-link
        ><router-link to="/favorites"><Star />我的收藏</router-link
        ><router-link to="/coupons"><Ticket />优惠券</router-link>
      </div>
      <router-link class="birthday" to="/birthday-calendar"
        ><Cake /><span
          >生日提醒<small>{{
            birthday.length
              ? birthday[0].personName +
                ' · ' +
                (birthday[0].isToday
                  ? '今天生日'
                  : birthday[0].daysUntil + ' 天后生日')
              : '记下生日，挑份好礼'
          }}</small></span
        ><ChevronRight
      /></router-link>
    </aside>
  </section>
  <section class="shelf">
    <div class="row-title">
      <component :is="deals.length ? Zap : Flame" fill="currentColor" />
      <h2>{{ deals.length ? '限时秒杀' : '人气好物' }}</h2>
      <span v-if="countdown && deals.length">距结束 {{ countdown }}</span
      ><span v-else>{{ rules[0]?.title || '满99包邮' }}</span
      ><router-link :to="deals.length ? '/seckill' : '/categories'"
        >查看更多 <ChevronRight
      /></router-link>
    </div>
    <div class="featured">
      <router-link
        v-for="p in deals.length ? deals.slice(0, 6) : selection"
        :key="p.id"
        :to="deals.length ? '/seckill' : '/products/' + p.id"
        ><StorePhoto :name="p.name || p.title" :url="p.coverUrl" /><strong>{{
          p.name || p.title
        }}</strong
        ><b>¥ {{ p.seckillPrice ?? p.minPrice }}</b></router-link
      >
    </div>
  </section>
  <div class="row-title">
    <Heart fill="currentColor" />
    <h2>猜你喜欢</h2>
    <button @click="offset += 5"><RefreshCw />换一批</button>
  </div>
  <div class="suggest">
    <router-link
      v-for="p in choices"
      :key="p.productId || p.id"
      :to="'/products/' + (p.productId || p.id)"
      ><StorePhoto :name="p.name" :url="p.coverUrl" />
      <div>
        {{ p.name }}<b>¥ {{ p.minPrice }}</b>
      </div></router-link
    >
  </div>
</template>
