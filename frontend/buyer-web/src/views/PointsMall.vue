<template>
  <section class="reward-page">
    <RewardHeader title="积分商城" />
    <div class="reward-hero">
      <Gift />
      <div>
        <small>可用积分</small><strong>{{ points?.balance ?? '—' }}</strong>
      </div>
      <router-link to="/coupons?tab=mine">查看我的券包 →</router-link>
    </div>
    <el-skeleton v-if="loading" animated />
    <el-empty v-else-if="failed" description="积分信息加载失败"
      ><el-button @click="load">重试</el-button></el-empty
    >
    <template v-else>
      <section class="reward-panel">
        <h2>积分兑券</h2>
        <div class="ticket-grid">
          <article v-for="item in items" :key="item.id" class="ticket">
            <div>
              <strong>{{ item.pointsCost }}</strong
              >积分
            </div>
            <section>
              <h3>{{ item.title }}</h3>
              <p>{{ item.couponCode }} · 剩余 {{ item.stock }} 份</p>
              <el-button
                round
                type="primary"
                :disabled="!!blocked(item) || !!saving"
                :loading="saving === item.id"
                @click="redeem(item)"
                >{{ blocked(item) || '立即兑换' }}</el-button
              >
            </section>
          </article>
        </div>
        <el-empty v-if="!items.length" description="暂无可兑换的优惠券" />
      </section>
      <PointsLedger :rows="ledger" />
    </template>
  </section>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Gift } from '@lucide/vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import RewardHeader from '../components/RewardHeader.vue'
import PointsLedger from '../components/PointsLedger.vue'
import http, { newIdempotentKey } from '../api'
const router = useRouter()
const items = ref([]),
  ledger = ref([]),
  mine = ref([]),
  points = ref(null),
  saving = ref(null),
  loading = ref(true),
  failed = ref(false)
const myCoupons = () => http.get('/promotions/coupons/mine/detail')
onMounted(load)
async function load() {
  if (!localStorage.getItem('token')) return router.replace('/login')
  loading.value = true
  failed.value = false
  try {
    const [list, account, history, vouchers] = await Promise.all([
      http.get('/promotions/points-mall/items'),
      http.get('/users/points'),
      http.get('/users/points/ledger'),
      myCoupons(),
    ])
    items.value = list
    points.value = account
    ledger.value = history
    mine.value = vouchers
  } catch (e) {
    failed.value = true
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
function blocked(item) {
  if (mine.value.some((v) => v.code === item.couponCode)) return '已领取过'
  if (item.stock <= 0) return '已兑完'
  if (!points.value || points.value.balance < item.pointsCost) return '积分不足'
  return ''
}
async function redeem(item) {
  if (saving.value || blocked(item)) return
  saving.value = item.id
  try {
    await ElMessageBox.confirm(
      '将使用 ' + item.pointsCost + ' 积分兑换「' + item.title + '」',
      '确认兑换',
      { confirmButtonText: '确认兑换', cancelButtonText: '取消' },
    )
    mine.value = await myCoupons()
    if (blocked(item)) return ElMessage.warning(blocked(item))
    await http.post(
      '/promotions/points-mall/items/' + item.id + '/redeem',
      null,
      { headers: { 'X-Idempotent-Key': newIdempotentKey() } },
    )
    ElMessage.success('兑换成功，请在我的券包查看')
    await load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') {
      ElMessage.error(e.message || '兑换失败')
      await load()
    }
  } finally {
    saving.value = null
  }
}
</script>
