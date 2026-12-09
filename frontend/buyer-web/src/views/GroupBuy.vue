<template>
  <div>
    <PageHeader title="拼团特惠" subtitle="开团或参团，成团后按拼团价下单" />
    <el-alert
      v-if="sharedTeam"
      type="success"
      :closable="false"
      show-icon
      class="share-banner"
      :title="`好友分享的拼团 · 口令 ${sharedTeam.shareCode} · ${sharedTeam.memberCount}/${sharedTeam.requiredMembers} 人`"
    >
      <template #default>
        <span v-if="sharedTeam.status === 'SUCCESS'">已凑满，参团成员可下单。</span>
        <span v-else-if="sharedTeam.status === 'OPEN'">还差 {{ sharedTeam.requiredMembers - sharedTeam.memberCount }} 人，快来参团吧。</span>
        <span v-else>该团已结束。</span>
        <el-button
          v-if="sharedTeam.status === 'OPEN' && !amMember(sharedTeam)"
          type="primary"
          size="small"
          style="margin-left:12px"
          @click="joinShared"
        >
          加入此团
        </el-button>
        <el-button
          v-if="sharedTeam.status === 'SUCCESS' && amMember(sharedTeam)"
          type="warning"
          size="small"
          style="margin-left:12px"
          @click="openCheckout(sharedTeam.teamId)"
        >
          拼团价下单
        </el-button>
      </template>
    </el-alert>

    <div v-loading="loading" class="grid">
      <el-card v-for="act in activities" :key="act.id" shadow="hover" class="card">
        <h3>{{ act.title }}</h3>
        <p class="meta">商品 #{{ act.productId }} · SKU #{{ act.skuId }}</p>
        <p class="price">
          <span class="group">¥{{ act.groupPrice }}</span>
          <span class="orig">¥{{ act.originalPrice }}</span>
        </p>
        <p class="meta">{{ act.requiredMembers }} 人成团 · {{ act.hoursToExpire || 24 }} 小时内有效</p>
        <a class="view-link" @click.prevent="router.push(`/products/${act.productId}`)">查看商品</a>
        <div class="actions">
          <el-button type="primary" round @click="openTeam(act.id)">我要开团</el-button>
        </div>
      </el-card>
      <el-empty v-if="!loading && !activities.length" description="暂无进行中的拼团活动" />
    </div>

    <el-dialog v-model="teamDialog" title="拼团详情" width="460px">
      <template v-if="currentTeam">
        <p><b>{{ currentTeam.activity?.title }}</b></p>
        <p>状态：{{ teamStatusLabel(currentTeam.status) }} · {{ currentTeam.memberCount }}/{{ currentTeam.requiredMembers }}</p>
        <p>分享口令：<code>{{ currentTeam.shareCode }}</code></p>
        <el-button size="small" @click="copyShare(currentTeam)">复制分享链接</el-button>
        <el-divider />
        <el-button
          v-if="currentTeam.status === 'OPEN' && !amMember(currentTeam)"
          type="primary"
          @click="joinTeam(currentTeam.teamId)"
        >
          加入拼团
        </el-button>
        <el-button
          v-if="currentTeam.status === 'SUCCESS' && amMember(currentTeam)"
          type="warning"
          @click="openCheckout(currentTeam.teamId)"
        >
          拼团价下单
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="checkoutVisible" title="拼团下单" width="420px">
      <el-select v-model="addressId" placeholder="收货地址" style="width:100%">
        <el-option v-for="a in addresses" :key="a.id" :label="`${a.receiverName} ${a.detail}`" :value="a.id" />
      </el-select>
      <template #footer>
        <el-button @click="checkoutVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitGroupOrder">提交订单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { newIdempotentKey } from '../api'
import PageHeader from '../components/PageHeader.vue'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const activities = ref([])
const sharedTeam = ref(null)
const teamDialog = ref(false)
const currentTeam = ref(null)
const checkoutVisible = ref(false)
const addresses = ref([])
const addressId = ref(null)
const pendingTeamId = ref(null)
const submitting = ref(false)
const myUserId = ref(null)

function teamStatusLabel(s) {
  if (s === 'OPEN') return '拼团中'
  if (s === 'SUCCESS') return '已成团'
  if (s === 'FAILED') return '已失败'
  return s
}

function amMember(team) {
  if (!team?.memberUserIds?.length || !myUserId.value) return false
  return team.memberUserIds.includes(myUserId.value)
}

onMounted(async () => {
  loading.value = true
  try {
    activities.value = await http.get('/promotions/group-buy/ongoing')
    const code = route.query.code
    if (code) {
      sharedTeam.value = await http.get(`/promotions/group-buy/teams/code/${encodeURIComponent(code)}`)
    }
    if (localStorage.getItem('token')) {
      try {
        const me = await http.get('/users/me')
        myUserId.value = me.id
      } catch { /* ignore */ }
    }
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
})

function requireLogin() {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return false
  }
  return true
}

async function openTeam(activityId) {
  if (!requireLogin()) return
  try {
    const team = await http.post(`/promotions/group-buy/activities/${activityId}/open`)
    currentTeam.value = team
    sharedTeam.value = team
    teamDialog.value = true
    const me = await http.get('/users/me')
    myUserId.value = me.id
    ElMessage.success('开团成功，分享给好友一起拼')
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function joinTeam(teamId) {
  if (!requireLogin()) return
  try {
    const team = await http.post(`/promotions/group-buy/teams/${teamId}/join`)
    currentTeam.value = team
    sharedTeam.value = team
    const me = await http.get('/users/me')
    myUserId.value = me.id
    if (team.status === 'SUCCESS') {
      ElMessage.success('拼团成功，可以下单啦')
    } else {
      ElMessage.success('参团成功')
    }
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function joinShared() {
  if (!sharedTeam.value) return
  await joinTeam(sharedTeam.value.teamId)
}

function copyShare(team) {
  const url = `${window.location.origin}/group-buy?code=${team.shareCode}`
  navigator.clipboard.writeText(url).then(
    () => ElMessage.success('分享链接已复制'),
    () => ElMessage.info(`请手动复制：${url}`)
  )
}

async function openCheckout(teamId) {
  if (!requireLogin()) return
  pendingTeamId.value = teamId
  addresses.value = await http.get('/users/addresses')
  if (!addresses.value.length) {
    ElMessage.warning('请先添加收货地址')
    router.push('/addresses')
    return
  }
  addressId.value = addresses.value.find((a) => a.isDefault === 1)?.id ?? addresses.value[0].id
  checkoutVisible.value = true
}

async function submitGroupOrder() {
  if (!pendingTeamId.value || !addressId.value) return
  submitting.value = true
  try {
    const detail = await http.post(
      '/trade/orders/group-buy',
      { teamId: pendingTeamId.value, addressId: addressId.value },
      { headers: { 'X-Idempotent-Key': newIdempotentKey() } }
    )
    checkoutVisible.value = false
    ElMessage.success('拼团订单已创建')
    router.push(`/orders/${detail.order.id}`)
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}
.card h3 {
  margin: 0 0 8px;
}
.meta {
  font-size: 13px;
  color: var(--hc-muted);
  margin: 0 0 8px;
}
.price {
  margin: 0 0 8px;
}
.price .group {
  font-size: 22px;
  font-weight: 700;
  color: #dc2626;
  margin-right: 8px;
}
.price .orig {
  text-decoration: line-through;
  color: var(--hc-muted);
  font-size: 14px;
}
.view-link {
  font-size: 13px;
  color: var(--el-color-primary);
  cursor: pointer;
  display: inline-block;
  margin-bottom: 12px;
}
.actions {
  margin-top: 8px;
}
.share-banner {
  margin-bottom: 16px;
}
code {
  background: #f1f5f9;
  padding: 2px 6px;
  border-radius: 4px;
}
</style>