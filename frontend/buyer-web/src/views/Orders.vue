<template>
  <section class="order-space">
    <header class="order-heading">
      <h1>我的订单</h1>
      <router-link to="/invoices"
        ><ReceiptText :size="17" />我的发票</router-link
      >
    </header>
    <div class="order-filter">
      <nav>
        <button
          v-for="(label, key) in { '': '全部订单', ...statuses }"
          :key="key"
          :aria-pressed="statusTab === key"
          @click="onTab(key)"
        >
          {{ label }}
        </button>
      </nav>
      <form @submit.prevent="search">
        <el-input
          v-model="keyword"
          aria-label="搜索订单号"
          placeholder="输入订单号"
          clearable
          @clear="search"
          ><template #append
            ><el-button native-type="submit" aria-label="搜索"
              ><Search :size="17" /></el-button></template
        ></el-input>
      </form>
    </div>
    <el-skeleton v-if="loading" animated :rows="8" />
    <el-empty v-else-if="failed" description="订单加载失败"
      ><el-button @click="load">重试</el-button></el-empty
    >
    <el-empty
      v-else-if="!orders.length"
      class="order-panel"
      description="没有符合条件的订单"
      ><el-button round @click="router.push('/categories')"
        >去逛逛</el-button
      ></el-empty
    >
    <template v-else>
      <article class="order-card" v-for="row in orders" :key="row.id">
        <header>
          <time>{{ dateText(row.createdAt) }}</time
          ><router-link :to="'/orders/' + row.id"
            >订单号　{{ row.orderNo }}</router-link
          ><span v-if="row.giftMode">礼盒</span>
          <el-button
            v-if="row.status !== 'CREATED'"
            link
            @click="contactCs(row)"
            >联系客服</el-button
          >
        </header>
        <div class="order-columns">
          <div class="order-lines">
            <el-skeleton v-if="!lines[row.id]" :rows="1" />
            <router-link
              v-else-if="!lines[row.id].length"
              :to="'/orders/' + row.id"
              >查看订单商品 →</router-link
            >
            <router-link
              v-for="item in lines[row.id]"
              :key="item.id"
              class="order-product"
              :to="'/orders/' + row.id"
            >
              <StorePhoto :name="item.productName" />
              <div>
                <b>{{ item.productName }}</b>
                <p>{{ item.skuName }}</p>
              </div>
              <small>× {{ item.quantity }}</small>
            </router-link>
          </div>
          <div>
            <template v-if="!row.hidePriceOnReceipt"
              ><strong>{{ money(row.payAmount) }}</strong
              ><small>含运费 {{ money(row.shippingFee) }}</small
              ><small v-if="row.pointsUsed"
                >使用 {{ row.pointsUsed }} 积分</small
              ></template
            ><span v-else>礼品单 · 已隐藏</span>
          </div>
          <div>
            <b class="order-status">{{ statusName(row.status) }}</b
            ><small v-if="row.status === 'CREATED'">{{
              countdownText(row.expireAt)
            }}</small
            ><router-link :to="'/orders/' + row.id">订单详情</router-link>
            <el-button v-if="row.trackingNo" link @click="logistics(row.id)"
              >查看物流</el-button
            >
          </div>
          <div class="order-actions">
            <template v-if="row.status === 'CREATED'"
              ><el-button
                round
                type="primary"
                :disabled="isExpired(row.expireAt)"
                @click="router.push('/orders/' + row.id)"
                >去支付</el-button
              ><el-button link @click="act(row, 'cancel')"
                >取消订单</el-button
              ></template
            >
            <el-button
              v-if="row.status === 'PAID'"
              link
              @click="act(row, 'cancel')"
              >取消并退款</el-button
            >
            <el-button
              v-if="row.status === 'SHIPPED'"
              round
              type="primary"
              @click="act(row, 'confirm')"
              >确认收货</el-button
            >
            <el-button
              v-if="row.status === 'COMPLETED'"
              link
              type="primary"
              @click="router.push('/orders/' + row.id + '#items')"
              >去评价</el-button
            >
            <el-button v-if="canAftersale(row)" link @click="afterSale(row)"
              >申请售后</el-button
            >
            <el-button
              v-if="canBuyAgain(row)"
              round
              plain
              type="primary"
              @click="buyAgain(row)"
              >再次购买</el-button
            >
          </div>
        </div>
        <footer v-if="row.trackingNo || row.receiverAddress">
          <span v-if="row.trackingNo"
            >{{ row.shippingCompany }}　{{ row.trackingNo }}</span
          ><span v-if="row.receiverAddress"
            >收货地址　{{ row.receiverAddress }}</span
          >
        </footer>
      </article>
      <el-pagination
        v-if="total > size"
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="load"
      />
    </template>
    <AftersaleApplyDialog ref="aftersaleDialog" />
  </section>
</template>
<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import { formatCountdown, isExpired } from '../utils/orderCountdown'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'
import StorePhoto from '../components/StorePhoto.vue'
import { Search, ReceiptText } from '@lucide/vue'
import { statuses, statusName, dateText, changeOrder } from '../utils/orders'
import { money } from '../utils/cartLines'
import '../styles/orders.css'
import AftersaleApplyDialog from '../components/AftersaleApplyDialog.vue'

const router = useRouter()
const loading = ref(true)
const failed = ref(false)
let request = 0
const lines = ref({})
const query = ref('')
function search() {
  query.value = keyword.value.trim()
  onTab()
}
async function act(row, action) {
  if (await changeOrder(row, action)) await load()
}
const orders = ref([])
const statusTab = ref('')
const keyword = ref('')
const page = ref(1)
const size = ref(10)
const total = ref(0)
const aftersaleDialog = ref(null)
const clockTick = ref(0)
let clockTimer = null

function canAftersale(row) {
  return ['PAID', 'SHIPPED', 'COMPLETED', 'REFUNDING'].includes(row.status)
}

onMounted(() => {
  load()
  clockTimer = setInterval(() => {
    clockTick.value++
  }, 1000)
})
onUnmounted(() => {
  if (clockTimer) clearInterval(clockTimer)
})

function countdownText(expireAt) {
  clockTick.value
  return formatCountdown(expireAt) || '—'
}

function canBuyAgain(row) {
  return ['COMPLETED', 'CANCELLED', 'SHIPPED', 'PAID'].includes(row.status)
}

function onTab(key) {
  if (typeof key === 'string') statusTab.value = key
  page.value = 1
  load()
}

async function load() {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  const current = ++request
  loading.value = true
  failed.value = false
  try {
    const res = await http.get('/trade/orders', {
      params: {
        status: statusTab.value || undefined,
        keyword: query.value || undefined,
        page: page.value,
        size: size.value,
      },
    })
    if (current !== request) return
    orders.value = res.records || []
    lines.value = {}
    for (const row of orders.value) {
      http
        .get('/trade/orders/' + row.id)
        .then((data) => {
          if (current === request) lines.value[row.id] = data.items || []
        })
        .catch(() => {
          if (current === request) lines.value[row.id] = []
        })
    }
    total.value = res.total || 0
  } catch (e) {
    if (current !== request) return
    failed.value = true
    ElMessage.error(e.message)
  } finally {
    if (current === request) loading.value = false
  }
}

function logistics(id) {
  router.push(`/orders/${id}/logistics`)
}

async function afterSale(row) {
  try {
    await aftersaleDialog.value.open(row.orderNo, { payAmount: row.payAmount })
    ElMessage.success('售后申请已提交')
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '提交失败')
  }
}

async function buyAgain(row) {
  try {
    const detail = await http.get(`/trade/orders/${row.id}`)
    for (const line of detail.items || []) {
      await http.post('/trade/cart', {
        skuId: line.skuId,
        quantity: line.quantity,
      })
    }
    ElMessage.success('已加入购物车')
    router.push('/cart')
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function contactCs(row) {
  try {
    const existing = await http.get('/aftersale/consults/by-order', {
      params: { orderId: row.id },
    })
    if (existing) {
      router.push(`/consults/${existing}`)
      return
    }
    const opened = await http.post('/aftersale/consults', {
      orderId: row.id,
      subject: `订单 ${row.orderNo} 咨询`,
    })
    router.push(`/consults/${opened.thread.id}`)
  } catch (e) {
    ElMessage.error(e.message || '无法打开客服')
  }
}
</script>
