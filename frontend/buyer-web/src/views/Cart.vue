<template>
  <section class="basket-page">
    <header class="basket-title">
      <h1>
        购物车 <small>{{ rows.length }} 款商品</small>
      </h1>
      <router-link to="/categories">继续购物 →</router-link>
    </header>
    <el-skeleton v-if="loading" :rows="7" animated />
    <el-empty v-else-if="failed" class="sheet" description="购物车加载失败"
      ><el-button @click="init">重试</el-button></el-empty
    >
    <el-empty
      v-else-if="!rows.length"
      class="sheet"
      description="购物车还是空的"
      ><el-button type="primary" round @click="router.push('/categories')"
        >去挑选商品</el-button
      ></el-empty
    >
    <template v-else>
      <div class="cart-columns cart-head">
        <el-checkbox
          :model-value="all"
          :indeterminate="partial"
          :disabled="busy || !valid.length"
          @change="toggle(valid, $event)"
          >全选</el-checkbox
        >
        <span>商品信息</span><span>单价</span><span>数量</span><span>小计</span
        ><span>操作</span>
      </div>
      <article
        v-for="group in groups"
        :key="group.key"
        class="sheet shop-block"
      >
        <header>
          <el-checkbox
            v-if="group.key !== 'invalid'"
            :model-value="group.rows.every(chosen)"
            :indeterminate="
              group.rows.some(chosen) && !group.rows.every(chosen)
            "
            :aria-label="'选择' + group.name"
            :disabled="busy"
            @change="toggle(group.rows, $event)"
          />
          <Store :size="18" /><router-link
            v-if="group.rows[0].shopId"
            :to="'/shops/' + group.key"
            >{{ group.name }}</router-link
          ><strong v-else>{{ group.name }}</strong>
          <span v-if="group.key !== 'invalid'" class="shop-count"
            >{{ group.rows.length }} 款</span
          >
        </header>
        <div
          v-for="r in group.rows"
          :key="r.skuId"
          class="cart-columns cart-line"
          :class="{ selected: chosen(r) }"
        >
          <el-checkbox
            :model-value="chosen(r)"
            :aria-label="'选择' + r.skuName"
            :disabled="!r.valid || busy"
            @change="toggle([r], $event)"
          />
          <div class="item-info">
            <StorePhoto :name="r.productName" :url="r.coverUrl" />
            <div>
              <router-link
                v-if="r.productId"
                :to="'/products/' + r.productId"
                >{{ r.productName }}</router-link><b v-else>{{
                r.productName || '商品暂不可用'
              }}</b>
              <p>{{ r.skuName }}</p>
              <small v-if="!r.valid">{{ r.invalidReason }}</small>
            </div>
          </div>
          <span>{{ money(r.price) }}</span>
          <el-input-number
            v-if="r.valid"
            :model-value="r.quantity"
            :value-on-clear="r.quantity"
            :min="1"
            :max="99"
            :precision="0"
            :disabled="busy"
            :aria-label="r.skuName + '数量'"
            @change="updateQty(r, $event)"
          />
          <span v-else>{{ r.quantity }}</span>
          <strong class="amount">{{ money(lineAmount(r)) }}</strong>
          <el-popconfirm
            title="从购物车移除这件商品？"
            confirm-button-text="移除"
            cancel-button-text="取消"
            @confirm="remove(r)"
          >
            <template #reference
              ><button class="remove" :disabled="busy">
                <Trash2 :size="15" />删除
              </button></template
            >
          </el-popconfirm>
        </div>
      </article>
      <div v-if="selected.length" class="benefits">
        <TicketPercent :size="19" />
        <span v-if="preview?.freeShipping">已享包邮</span
        ><span v-else-if="shipGap > 0"
          >再买 <b>{{ money(shipGap) }}</b> 可包邮</span
        >
        <span v-if="preview?.fullReductionDiscount"
          >满减已省 {{ money(preview.fullReductionDiscount) }}</span
        >
        <span v-if="nextRule"
          >再买 <b>{{ money(promoGap) }}</b> 可享「{{ nextRule.title }}」</span
        >
        <span v-if="!preview && !nextRule">运费与优惠将在结算时核算</span>
        <button v-if="best" :disabled="busy" @click="add([best])">
          凑单加购 · {{ best.name }} {{ money(best.price) }}
          {{ gapAfterAdd > 0 ? '（还差 ' + money(gapAfterAdd) + '）' : '' }} ＋
        </button>
      </div>
      <section v-if="related.length" class="suggestions">
        <header class="basket-title">
          <h2>搭配购买</h2>
          <el-button
            plain
            round
            type="primary"
            :disabled="!picks.length || busy"
            @click="add(related.filter((x) => picks.includes(x.skuId)))"
            >加购已选（{{ picks.length }}）</el-button
          >
        </header>
        <p class="muted">{{ explanation }}</p>
        <div class="suggestion-grid">
          <article v-for="item in related" :key="item.skuId" class="sheet">
            <el-checkbox
              :model-value="picks.includes(item.skuId)"
              @change="pick(item.skuId, $event)"
              :aria-label="'搭配' + item.name"
            />
            <StorePhoto :url="item.coverUrl" :name="item.name" />
            <div>
              <router-link :to="'/products/' + item.productId">{{
                item.name
              }}</router-link>
              <p>{{ item.skuName }}</p>
              <small>{{ item.reason || channelLabel(item.channel) }}</small>
              <div class="suggestion-price">
                <b>{{ money(item.price) }}</b><button
                  :disabled="busy"
                  :aria-label="'加购' + item.name"
                  @click="add([item])"
                >
                  <Plus :size="16" />
                </button>
              </div>
            </div>
          </article>
        </div>
      </section>
      <div class="checkout-dock">
        <el-checkbox
          :model-value="all"
          :indeterminate="partial"
          :disabled="busy || !valid.length"
          @change="toggle(valid, $event)"
          >全选</el-checkbox
        >
        <span
          >已选 <b>{{ count }}</b> 件</span
        >
        <span v-if="route.query.gift === '1'" class="gift-note">礼盒模式</span>
        <div class="totals">
          <small v-if="preview"
            >含运费 {{ money(preview.shippingFee) }} · 已减
            {{ money(preview.fullReductionDiscount) }}</small
          >
          {{ preview ? '预估应付' : '商品合计' }}
          <strong>{{ money(preview?.payAmount ?? goods) }}</strong>
        </div>
        <el-button
          round
          type="primary"
          :disabled="busy || !selected.length"
          @click="proceed"
          >去结算（{{ count }}）</el-button
        >
      </div>
    </template>
  </section>
</template>
<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { Store, Trash2, TicketPercent, Plus } from '@lucide/vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import StorePhoto from '../components/StorePhoto.vue'
import {
  useCartLines,
  selectionKey,
  money,
  lineAmount,
} from '../utils/cartLines'
import http from '../api'
import '../styles/checkout.css'
const route = useRoute(),
  router = useRouter()
const { rows, groups, loadLines } = useCartLines()
const loading = ref(true),
  failed = ref(false),
  busy = ref(false)
const ids = ref([]),
  rules = ref([]),
  preview = ref(null)
const related = ref([]),
  explanation = ref(''),
  picks = ref([])
const valid = computed(() => rows.value.filter((r) => r.valid))
const chosen = (r) => r.valid && ids.value.includes(r.skuId)
const selected = computed(() => valid.value.filter(chosen))
const count = computed(() =>
  selected.value.reduce((sum, r) => sum + r.quantity, 0),
)
const goods = computed(() =>
  selected.value.reduce((sum, r) => sum + lineAmount(r), 0),
)
const all = computed(() => valid.value.length > 0 && valid.value.every(chosen))
const partial = computed(() => !!selected.value.length && !all.value)
const shipGap = computed(() => Number(preview.value?.freeShippingGap ?? 0))
const nextRule = computed(() =>
  rules.value.find((r) => Number(r.minAmount) > goods.value),
)
const promoGap = computed(
  () => Number(nextRule.value?.minAmount || 0) - goods.value,
)
const best = computed(() => {
  const gap = shipGap.value || promoGap.value
  if (gap <= 0) return null
  return related.value
    .filter((i) => Number(i.price) > 0 && Number(i.price) <= gap + 35)
    .sort((a, b) => Math.abs(a.price - gap) - Math.abs(b.price - gap))[0]
})
const gapAfterAdd = computed(
  () => (shipGap.value || promoGap.value) - Number(best.value?.price || 0),
)
function channelLabel(ch) {
  return (
    { SAME: '同类兴趣', RELATED: '关联配套', COOCCUR: '常一起买', HOT: '热销' }[
      ch
    ] ||
    ch ||
    '推荐'
  )
}

function toggle(lines, on) {
  const next = new Set(ids.value)
  for (const row of lines)
    if (on) next.add(row.skuId)
    else next.delete(row.skuId)
  ids.value = [...next]
  sessionStorage.setItem(selectionKey(), JSON.stringify(ids.value))
}
function pick(id, on) {
  picks.value = on ? [...picks.value, id] : picks.value.filter((x) => x !== id)
}
onMounted(init)
async function init() {
  if (!localStorage.getItem('token')) return router.replace('/login')
  loading.value = true
  failed.value = false
  try {
    await loadLines()
    const saved = sessionStorage.getItem(selectionKey())
    const previous = saved ? JSON.parse(saved) : null
    ids.value = valid.value
      .map((r) => r.skuId)
      .filter((id) => !previous || previous.includes(id))
    rules.value = (
      await http.get('/promotions/full-reduction/rules').catch(() => [])
    ).sort((a, b) => a.minAmount - b.minAmount)
  } catch {
    failed.value = true
  } finally {
    loading.value = false
  }
}
watch(
  () => selected.value.map((r) => r.skuId + ':' + r.quantity).join(','),
  (key, _, cleanup) => {
    preview.value = null
    if (!key) return
    let stale = false
    const timer = setTimeout(async () => {
      const data = await http
        .post('/trade/cart/preview', {
          skuIds: selected.value.map((r) => r.skuId),
          deliveryPreference: 'NORMAL',
        })
        .catch(() => null)
      if (!stale) preview.value = data
    }, 180)
    cleanup(() => {
      stale = true
      clearTimeout(timer)
    })
  },
)
watch(
  () =>
    selected.value.map((r) => r.skuId).join(',') +
    '|' +
    rows.value.map((r) => r.skuId).join(','),
  (key, _, cleanup) => {
    related.value = []
    picks.value = []
    const skuIds = key.split('|')[0]
    if (!skuIds) return
    let stale = false
    const timer = setTimeout(async () => {
      const data = await http
        .get('/search/recommend/checkout-related', {
          params: { skuIds, limit: 4 },
        })
        .catch(() => null)
      if (stale || !data) return
      const inCart = new Set(rows.value.map((r) => r.skuId))
      related.value = (data.items || []).filter(
        (it) => it.skuId && !inCart.has(it.skuId),
      )
      explanation.value =
        data.explanation ||
        [...(data.seedTags || []), ...(data.relatedTags || [])].join(' · ')
    }, 250)
    cleanup(() => {
      stale = true
      clearTimeout(timer)
    })
  },
)
async function change(action) {
  if (busy.value) return
  busy.value = true
  try {
    await action()
  } catch (e) {
    ElMessage.error(e.message || '购物车更新失败')
  } finally {
    busy.value = false
    window.dispatchEvent(new Event('mall-cart-updated'))
  }
}
function updateQty(row, value) {
  if (!Number.isInteger(value) || value < 1 || value > 99) return
  change(async () => {
    await http.put('/trade/cart', { skuId: row.skuId, quantity: value })
    row.quantity = value
  })
}
function remove(row) {
  change(async () => {
    await http.delete('/trade/cart/' + row.skuId)
    rows.value = rows.value.filter((r) => r.skuId !== row.skuId)
    toggle([row], false)
    if (!rows.value.length) sessionStorage.removeItem(selectionKey())
    ElMessage.success('已移除')
  })
}
function add(items) {
  change(async () => {
    const added = []
    try {
      for (const item of items) {
        await http.post('/trade/cart', { skuId: item.skuId, quantity: 1 })
        added.push(item)
      }
    } finally {
      if (added.length) {
        try {
          await loadLines()
        } catch (e) {
          failed.value = true
          throw e
        }
        toggle(
          valid.value.filter((r) => added.some((a) => a.skuId === r.skuId)),
          true,
        )
        ElMessage.success('已加购 ' + added.length + ' 件商品')
      }
    }
  })
}
function proceed() {
  if (!selected.value.length || busy.value) return
  const skuIds = selected.value.map((r) => r.skuId)
  sessionStorage.setItem(selectionKey(), JSON.stringify(skuIds))
  router.push({
    path: '/checkout',
    query: { skuIds: skuIds.join(','), gift: route.query.gift },
  })
}
</script>
