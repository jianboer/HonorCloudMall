<template>
  <section class="order-space">
    <header class="account-heading">
      <h1>我的发票</h1>
      <router-link to="/orders">← 我的订单</router-link>
    </header>
    <div class="order-panel" v-loading="loading">
      <header class="order-heading">
        <h2>电子发票 · {{ rows.length }} 张</h2>
        <el-button round type="primary" @click="open">申请开票</el-button>
      </header>
      <el-empty
        v-if="!rows.length && !loading"
        description="暂无发票，可为已支付的订单申请开票"
      />
      <div v-if="rows.length" class="account-tabs">
        <button
          v-for="(label, key) in {
            '': '全部',
            PENDING: '待开具',
            ISSUED: '已开具',
          }"
          :key="key"
          :aria-pressed="filter === key"
          @click="filter = key"
        >
          {{ label }}
        </button>
      </div>
      <el-empty
        v-if="rows.length && !filtered.length"
        description="暂无这类发票"
      />
      <article v-for="r in filtered" :key="r.id" class="invoice-row">
        <ReceiptText />
        <div>
          <b>{{ r.title }}</b>
          <p>
            <router-link :to="'/orders/' + r.orderId"
              >订单号　{{ r.orderNo }}</router-link
            >
          </p>
        </div>
        <strong>{{ money(r.amount) }}</strong><span>{{
          r.status === 'ISSUED'
            ? '已开具'
            : r.status === 'PENDING'
              ? '待开具'
              : r.status
        }}</span
        ><time>{{ dateText(r.issuedAt) }}</time>
      </article>
    </div>
    <el-dialog
      v-model="showApply"
      title="申请电子发票"
      width="480px"
      align-center
    >
      <el-form label-width="80px">
        <el-form-item label="订单号"
          ><el-select
            v-model="form.orderId"
            filterable
            remote
            :remote-method="lookup"
            :loading="searching"
            placeholder="输入订单号搜索已支付订单"
            no-data-text="没有符合条件的订单"
          >
            <el-option
              v-for="o in options"
              :key="o.id"
              :label="o.orderNo + ' · ' + money(o.payAmount)"
              :value="o.id"
            /> </el-select
        ></el-form-item>
        <el-form-item label="发票抬头"
          ><el-input v-model="form.title" placeholder="个人或单位名称"
        /></el-form-item>
        <el-form-item label="税号"
          ><el-input v-model="form.taxNo" placeholder="选填"
        /></el-form-item>
      </el-form>
      <template #footer
        ><el-button @click="showApply = false">取消</el-button
        ><el-button
          type="primary"
          :disabled="!form.orderId || !form.title.trim()"
          :loading="saving"
          @click="apply"
          >提交申请</el-button
        ></template
      >
    </el-dialog>
  </section>
</template>
<script setup>
import { ReceiptText } from '@lucide/vue'
import { money } from '../utils/cartLines'
import { dateText } from '../utils/orders'
import '../styles/orders.css'

import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const rows = ref([])
const filter = ref('')
const filtered = computed(() =>
  rows.value.filter((r) => !filter.value || r.status === filter.value),
)
const showApply = ref(false)
const form = reactive({ orderId: null, title: '', taxNo: '' })

onMounted(async () => {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  await load()
})

async function load() {
  loading.value = true
  try {
    rows.value = await http.get('/trade/invoices')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

const searching = ref(false),
  saving = ref(false),
  options = ref([])
let seq = 0
function open() {
  Object.assign(form, { orderId: null, title: '', taxNo: '' })
  showApply.value = true
  lookup('')
}
async function lookup(keyword) {
  const current = ++seq
  searching.value = true
  try {
    const data = await http.get('/trade/orders', {
      params: { page: 1, size: 50, keyword: keyword.trim() || undefined },
    })
    if (current === seq)
      options.value = data.records.filter(
        (o) =>
          ['PAID', 'SHIPPED', 'COMPLETED'].includes(o.status) &&
          !rows.value.some((r) => r.orderNo === o.orderNo),
      )
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    if (current === seq) searching.value = false
  }
}
async function apply() {
  if (saving.value) return
  saving.value = true
  try {
    await http.post('/trade/invoices', form)
    ElMessage.success('发票申请已提交')
    filter.value = ''
    showApply.value = false
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    saving.value = false
  }
}
</script>
