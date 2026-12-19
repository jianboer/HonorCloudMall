<template>
  <section class="reward-page">
    <RewardHeader :title="name" events />
    <el-skeleton v-if="loading" animated :rows="8" />
    <el-empty v-else-if="failed" class="reward-panel" description="活动加载失败"
      ><el-button @click="load">重新加载</el-button></el-empty
    >
    <DealGrid
      v-else-if="items.length"
      :items="items"
      label="立即抢购"
      :busy="busy"
      @action="select"
    />
    <el-empty
      v-else
      class="reward-panel"
      :description="'暂无进行中的' + name + '活动'"
      ><el-button plain round @click="load">刷新活动</el-button
      ><el-button type="primary" round @click="router.push('/categories')"
        >逛逛其他商品</el-button
      ></el-empty
    >
    <el-dialog
      v-model="visible"
      :title="'确认' + name + '订单'"
      width="460px"
      align-center
      :show-close="!busy"
      :close-on-click-modal="!busy"
      :close-on-press-escape="!busy"
    >
      <template v-if="pending">
        <div class="offer-summary">
          <b>{{ pending.productName }}</b> {{ pending.skuName }} × 1
          <strong>{{
            money(pending.flashPrice ?? pending.seckillPrice)
          }}</strong>
        </div>
        <el-select
          v-model="addressId"
          placeholder="请选择收货地址"
          aria-label="收货地址"
        >
          <el-option
            v-for="a in addresses"
            :key="a.id"
            :value="a.id"
            :label="
              [
                a.receiverName,
                a.receiverPhone,
                a.province,
                a.city,
                a.district,
                a.detail,
              ]
                .filter(Boolean)
                .join(' ')
            "
          />
        </el-select>
        <p>确认后将抢购并生成待付款订单，运费以订单为准。</p>
      </template>
      <template #footer
        ><el-button :disabled="busy" @click="visible = false">取消</el-button
        ><el-button
          type="primary"
          :loading="busy"
          :disabled="!addressId"
          @click="submit"
          >确认抢购并下单</el-button
        ></template
      >
    </el-dialog>
  </section>
</template>
<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { newIdempotentKey } from '../api'
import { money } from '../utils/cartLines'
import { useAccountList } from '../utils/accountList'
import { loadOffers } from '../utils/offers'
import DealGrid from './DealGrid.vue'
import RewardHeader from './RewardHeader.vue'
const props = defineProps({ flash: Boolean })
const name = props.flash ? '限时购' : '限时秒杀',
  type = props.flash ? 'flash' : 'seckill'
const router = useRouter()
const {
  rows: items,
  loading,
  failed,
  load,
} = useAccountList(() => loadOffers(type))
const visible = ref(false),
  busy = ref(false),
  pending = ref(null),
  addresses = ref([]),
  addressId = ref(null)
async function select(row) {
  if (!localStorage.getItem('token')) return router.push('/login')
  if (busy.value) return
  busy.value = true
  try {
    addresses.value = await http.get('/users/addresses')
    if (!addresses.value.length) {
      ElMessage.warning('请先添加收货地址')
      return router.push('/addresses')
    }
    addressId.value = (
      addresses.value.find((a) => a.isDefault) || addresses.value[0]
    ).id
    pending.value = row
    visible.value = true
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    busy.value = false
  }
}
function requestOptions() {
  return { headers: { 'X-Idempotent-Key': newIdempotentKey() } }
}
async function submit() {
  if (busy.value || !pending.value || !addressId.value) return
  const row = pending.value
  if (Date.parse(row.endTime) <= Date.now()) {
    visible.value = false
    ElMessage.warning('活动已结束')
    return load()
  }
  const id = props.flash ? row.itemId : row.id
  const claimPath = props.flash
    ? '/promotions/flash/items/'
    : '/promotions/seckill/'
  const body = {
    addressId: addressId.value,
    [props.flash ? 'flashItemId' : 'seckillActivityId']: id,
  }
  busy.value = true
  try {
    try {
      await http.post(claimPath + id + '/claim', null, requestOptions())
    } catch (e) {
      if (!e.message?.includes('已抢到名额')) throw e
    }
    const detail = await http.post(
      '/trade/orders/' + type,
      body,
      requestOptions(),
    )
    visible.value = false
    ElMessage.success('订单已生成，请尽快支付')
    await router.push('/orders/' + detail.order.id)
  } catch (e) {
    ElMessage.error(e.message || '下单失败，请查看我的订单')
  } finally {
    busy.value = false
  }
}
</script>
