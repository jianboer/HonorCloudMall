<template>
  <el-drawer
    v-model="visible"
    class="fulfillment"
    :title="shipping ? '订单发货' : '订单详情'"
    size="min(540px,96vw)"
    :close-on-click-modal="false"
    :show-close="!sending"
    :close-on-press-escape="!sending"
    @closed="emit('close')"
  >
    <div class="summary">
      <strong>{{ order.orderNo }}</strong><el-tag round>{{
        labelOf(order.status)
      }}</el-tag
      ><small>下单时间　{{ time(order.createdAt) }}</small>
    </div>
    <h3><ReceiptText />订单信息</h3>
    <dl>
      <template v-for="(value, label) in fields" :key="label"
        ><dt>{{ label }}</dt>
        <dd>{{ value }}</dd></template
      >
    </dl>
    <h3><Truck />本店履约</h3>
    <p v-if="checking">正在核对本店履约状态…</p>
    <div v-else-if="failure" role="alert">
      {{ failure }}
      <el-button type="primary" link @click="check">重新核对</el-button>
    </div>
    <p v-else-if="!records.length">暂无本店履约记录</p>
    <div v-else v-for="r in records" :key="r.id" class="record">
      <strong>{{ labelOf(r.status) }}</strong>
      <p v-if="r.shippingCompany || r.trackingNo">
        {{ r.shippingCompany }}　{{ r.trackingNo }}
      </p>
      <small v-if="r.shippedAt">发货时间　{{ time(r.shippedAt) }}</small>
    </div>
    <el-form
      v-if="shipping && eligible"
      label-position="top"
      :disabled="sending"
      @submit.prevent
    >
      <el-form-item label="物流公司" required
        ><el-input
          v-model="company"
          maxlength="64"
          placeholder="填写实际承运公司"
      /></el-form-item>
      <el-form-item label="物流单号" required
        ><el-input
          v-model="tracking"
          maxlength="64"
          placeholder="请输入运单号"
          @input="message = ''"
      /></el-form-item>
      <p>请核对物流信息，提交后本店将标记为已发货。</p>
    </el-form>
    <template #footer>
      <p v-if="message" role="alert">{{ message }}</p>
      <el-button :disabled="sending" @click="visible = false">关闭</el-button>
      <el-button
        v-if="eligible"
        type="primary"
        :disabled="checking"
        :loading="sending"
        @click="confirm"
        >{{ shipping ? '确认发货' : '填写物流' }}</el-button
      >
    </template>
  </el-drawer>
</template>
<script setup>
import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
import { Truck, ReceiptText } from '@lucide/vue'
import { ElMessage } from 'element-plus'
import http, { merchantShopParams, newIdempotentKey } from '../api'
import { money, time, labelOf } from '../orderDisplay'
const props = defineProps({ order: Object, shipping: Boolean })
const emit = defineEmits(['close', 'sent', 'refresh'])
const order = props.order,
  params = merchantShopParams(),
  path = '/merchant/orders/' + order.id
const visible = ref(true),
  shipping = ref(props.shipping),
  records = ref([]),
  failure = ref(''),
  checking = ref(false),
  sending = ref(false),
  company = ref(''),
  tracking = ref(''),
  message = ref('')
const fields = computed(() => ({
  实付金额: money(order.payAmount),
  运费: money(order.shippingFee),
  抵扣积分: order.pointsUsed ?? '—',
  付款时间: time(order.paidAt),
  期望送达: order.preferredDeliveryDate || '未指定',
  订单备注: order.remark || '无',
}))
const eligible = computed(
  () =>
    !failure.value &&
    order.status === 'PAID' &&
    records.value.length === 1 &&
    records.value[0].status === 'WAIT_SHIP',
)
const controller = new AbortController()
onBeforeUnmount(() => controller.abort())
onMounted(check)
async function check() {
  if (checking.value) return false
  checking.value = true
  failure.value = ''
  try {
    const list = await http.get(path + '/fulfillments', {
      params,
      signal: controller.signal,
    })
    records.value = (list || []).filter(
      (r) => r.shopId == null || String(r.shopId) === String(params.shopId),
    )
    if (records.value.some((r) => r.status === 'SHIPPED'))
      emit('sent', order.id)
    return eligible.value
  } catch (e) {
    failure.value = e.message || '无法核对履约状态'
    return false
  } finally {
    checking.value = false
  }
}
async function confirm() {
  if (sending.value || checking.value || !eligible.value) return
  if (!shipping.value) {
    shipping.value = true
    return
  }
  const shippingCompany = company.value.trim(),
    trackingNo = tracking.value.trim()
  if (!shippingCompany || !trackingNo || /\s/.test(trackingNo)) {
    message.value = '请填写物流公司和单号，单号中不能包含空格'
    return
  }
  sending.value = true
  message.value = ''
  try {
    if (!(await check()) || controller.signal.aborted) return
    if (merchantShopParams().shopId !== params.shopId) {
      message.value = '店铺已切换，请重新打开订单'
      return
    }
    await http.post(
      path + '/ship',
      { shippingCompany, trackingNo },
      { params, headers: { 'X-Idempotent-Key': newIdempotentKey() } },
    )
    emit('sent', order.id)
    emit('refresh')
    visible.value = false
    ElMessage.success('本店发货成功')
  } catch (e) {
    message.value = e.message || '提交失败，请核对履约状态'
    await check()
    if (records.value.some((r) => r.status === 'SHIPPED')) {
      message.value = '本店已发货，请勿重复提交'
      emit('refresh')
    }
  } finally {
    sending.value = false
  }
}
</script>
<style scoped>
.summary,
.record {
  padding: 16px;
  border-radius: 12px;
  background: var(--hc-soft);
  overflow-wrap: anywhere;
}
.summary .el-tag {
  float: right;
}
small {
  display: block;
  margin-top: 8px;
}
small,
p,
dt {
  font-size: 14px;
  color: var(--hc-muted);
}
h3 {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 17px;
  margin: 20px 0 12px;
}
h3 svg {
  width: 19px;
  color: var(--hc-primary);
}
dl {
  display: grid;
  grid-template-columns: 100px 1fr;
  font-size: 14px;
  gap: 12px;
}
dd {
  margin: 0;
  text-align: right;
  overflow-wrap: anywhere;
}
.record {
  background: var(--hc-bg);
  margin-bottom: 16px;
}
[role='alert'] {
  color: var(--hc-strong);
  text-align: left;
}
:global(.fulfillment .el-drawer__header) {
  margin-bottom: 0;
}
:global(.fulfillment .el-drawer__footer) {
  border-top: 1px solid var(--hc-line);
}
</style>
