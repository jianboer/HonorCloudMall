<template>
  <section class="reward-page">
    <RewardHeader title="拼团特惠" events />
    <form class="reward-panel team-search" @submit.prevent="find">
      <Users :size="20" /><b>好友邀约</b>
      <el-input
        v-model.trim="code"
        clearable
        placeholder="输入好友分享的拼团口令"
        aria-label="拼团口令"
      />
      <el-button
        round
        native-type="submit"
        type="primary"
        :disabled="!code || busy"
        >查看拼团</el-button
      >
    </form>
    <section v-if="team" class="reward-panel team-info">
      <header class="reward-row">
        <h2>{{ team.activity?.title || '好友拼团' }} · {{ status }}</h2>
        <el-button link type="primary" :disabled="busy" @click="refresh"
          >刷新状态</el-button
        >
      </header>
      <p v-if="team.activity">
        拼团价 {{ money(team.activity.groupPrice) }}　{{ team.memberCount }} /
        {{ team.requiredMembers }} 人
        <span v-if="team.status === 'OPEN'"
          >· 有效至 {{ dateText(team.expireAt) }}</span
        >
      </p>
      <el-progress
        :percentage="
          Math.min(
            100,
            Math.round((100 * team.memberCount) / team.requiredMembers),
          )
        "
        :show-text="false"
      />
      <div class="team-actions">
        <span
          >分享口令　<b>{{ team.shareCode }}</b></span
        >
        <el-button v-if="team.status === 'OPEN'" round plain @click="share"
          >复制分享链接</el-button
        >
        <el-button
          v-if="team.status === 'OPEN' && !amMember"
          round
          type="primary"
          :loading="busy"
          @click="join"
          >加入此团</el-button
        >
        <el-button
          v-if="team.status === 'SUCCESS' && amMember"
          round
          type="primary"
          :loading="busy"
          @click="openCheckout"
          >拼团价下单</el-button
        >
        <el-button
          v-else-if="team.status === 'SUCCESS' && !userId"
          round
          @click="login"
          >登录查看参团资格</el-button
        >
        <span v-else-if="team.status === 'SUCCESS' && !amMember">此团已满</span>
      </div>
    </section>
    <el-skeleton v-if="loading" animated />
    <el-empty v-else-if="failed" description="活动加载失败"
      ><el-button @click="load">重试</el-button></el-empty
    >
    <DealGrid
      v-else-if="items.length"
      :items="items"
      label="我要开团"
      :busy="busy"
      @action="openTeam"
    />
    <el-empty v-else class="reward-panel" description="暂无进行中的拼团活动" />
    <el-dialog
      v-model="checkout"
      title="确认拼团订单"
      width="460px"
      :close-on-click-modal="false"
      :show-close="!busy"
      :close-on-press-escape="!busy"
    >
      <p class="offer-summary">
        <b>{{ team?.activity?.title }}</b
        ><strong>{{ money(team?.activity?.groupPrice) }}</strong>
      </p>
      <el-select
        v-model="addressId"
        placeholder="收货地址"
        aria-label="收货地址"
      >
        <el-option
          v-for="a in addresses"
          :key="a.id"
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
          :value="a.id"
        />
      </el-select>
      <template #footer
        ><el-button :disabled="busy" @click="checkout = false">取消</el-button
        ><el-button
          type="primary"
          :loading="busy"
          :disabled="!addressId"
          @click="submit"
          >提交订单</el-button
        ></template
      >
    </el-dialog>
  </section>
</template>
<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Users } from '@lucide/vue'
import { money } from '../utils/cartLines'
import { dateText } from '../utils/orders'
import { useAccountList } from '../utils/accountList'
import { loadOffers } from '../utils/offers'
import http, { newIdempotentKey } from '../api'
import RewardHeader from '../components/RewardHeader.vue'
import DealGrid from '../components/DealGrid.vue'
const router = useRouter(),
  route = useRoute()
const {
  rows: items,
  loading,
  failed,
  load,
} = useAccountList(() => loadOffers('group-buy'))
const code = ref(''),
  team = ref(null),
  busy = ref(false),
  checkout = ref(false),
  addresses = ref([]),
  addressId = ref(null)
const userId = ref(Number(localStorage.getItem('userId')))
const amMember = computed(
  () => !!userId.value && team.value?.memberUserIds?.includes(userId.value),
)
const status = computed(
  () =>
    ({ OPEN: '拼团中', SUCCESS: '已成团', FAILED: '未成团' })[
      team.value?.status
    ] || '已结束',
)
const base = '/promotions/group-buy/'
function login() {
  return router.push({
    path: '/login',
    query: { groupCode: team.value?.shareCode || route.query.code },
  })
}
async function run(action) {
  if (busy.value) return
  busy.value = true
  try {
    await action()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    busy.value = false
  }
}
async function refresh() {
  const id = team.value?.shareCode || route.query.code
  if (!id) return
  await run(async () => {
    const result = await http.get(base + 'teams/code/' + encodeURIComponent(id))
    if (route.query.code === id) team.value = result
  })
}
watch(
  () => route.query.code,
  async (value) => {
    code.value = String(value || '')
    checkout.value = false
    if (team.value?.shareCode === value) return
    team.value = null
    if (value) await refresh()
  },
  { immediate: true },
)
if (!userId.value && localStorage.getItem('token'))
  http
    .get('/users/me')
    .then((me) => (userId.value = me.id))
    .catch(() => {})
function find() {
  if (!code.value) return
  if (code.value === route.query.code) return refresh()
  router.push({ path: '/group-buy', query: { code: code.value } })
}
function openTeam(item) {
  if (!localStorage.getItem('token')) return login()
  run(async () => {
    team.value = await http.post(base + 'activities/' + item.id + '/open')
    await router.replace({
      path: '/group-buy',
      query: { code: team.value.shareCode },
    })
    window.scrollTo(0, 0)
    ElMessage.success('开团成功，分享给好友一起拼')
  })
}
function join() {
  if (!localStorage.getItem('token')) return login()
  run(async () => {
    team.value = await http.post(base + 'teams/' + team.value.teamId + '/join')
    ElMessage.success(
      team.value.status === 'SUCCESS' ? '拼团成功，可以下单了' : '已加入拼团',
    )
  })
}
async function share() {
  const url =
    location.origin +
    '/group-buy?code=' +
    encodeURIComponent(team.value.shareCode)
  try {
    await navigator.clipboard.writeText(url)
    ElMessage.success('分享链接已复制')
  } catch {
    await ElMessageBox.alert(url, '请复制分享链接').catch(() => {})
  }
}
function openCheckout() {
  if (!localStorage.getItem('token')) return login()
  run(async () => {
    addresses.value = await http.get('/users/addresses')
    if (!addresses.value.length) {
      ElMessage.warning('请先添加收货地址')
      return router.push('/addresses')
    }
    addressId.value = (
      addresses.value.find((a) => a.isDefault) || addresses.value[0]
    ).id
    checkout.value = true
  })
}
function submit() {
  if (!addressId.value || team.value?.status !== 'SUCCESS' || !amMember.value)
    return
  run(async () => {
    const detail = await http.post(
      '/trade/orders/group-buy',
      { teamId: team.value.teamId, addressId: addressId.value },
      { headers: { 'X-Idempotent-Key': newIdempotentKey() } },
    )
    checkout.value = false
    router.push('/orders/' + detail.order.id)
  })
}
</script>
