<template>
  <div v-loading="loading">
    <PageHeader title="个人中心" subtitle="资料、会员权益与积分流水" />
    <el-row :gutter="20">
      <el-col :xs="24" :md="10">
        <div class="profile-hero" v-if="profile">
          <div class="profile-avatar">{{ avatarLetter }}</div>
          <h2 class="profile-name">{{ profile.nickname || profile.username }}</h2>
          <p class="profile-user">@{{ profile.username }}</p>
          <div class="profile-points">
            <span class="balance">{{ points?.balance ?? 0 }}</span>
            <span class="unit">积分</span>
            <el-tag round type="warning" style="margin-left:12px">{{ tierLabel }}</el-tag>
          </div>
        </div>
        <el-card class="quick-links">
          <template #header>快捷入口</template>
          <div class="link-grid">
            <button v-for="item in links" :key="item.path" type="button" class="link-tile" @click="router.push(item.path)">
              <span class="link-icon">{{ item.icon }}</span>
              <span>{{ item.label }}</span>
            </button>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="14">
        <el-card>
          <template #header>基本资料</template>
          <el-form v-if="profile" :model="form" label-width="80px">
            <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
            <el-form-item label="手机"><el-input v-model="form.phone" /></el-form-item>
            <el-button type="primary" @click="save">保存</el-button>
          </el-form>
        </el-card>
        <el-card style="margin-top:20px">
          <template #header>修改密码</template>
          <el-form :model="pwd" label-width="90px">
            <el-form-item label="原密码"><el-input v-model="pwd.oldPassword" type="password" show-password /></el-form-item>
            <el-form-item label="新密码"><el-input v-model="pwd.newPassword" type="password" show-password /></el-form-item>
            <el-button type="primary" @click="changePwd">更新密码</el-button>
          </el-form>
        </el-card>
        <el-card style="margin-top:20px">
          <template #header>账户</template>
          <p class="logout-hint">退出后需重新登录才能下单、查看订单等。</p>
          <el-button type="danger" plain @click="logout">退出登录</el-button>
        </el-card>
        <el-card style="margin-top:20px">
          <template #header>积分流水</template>
          <el-table :data="ledger" size="small" stripe>
            <el-table-column prop="delta" label="变动" width="80" />
            <el-table-column prop="reason" label="说明" />
            <el-table-column prop="refNo" label="关联单号" width="160" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { clearAuth } from '../api'
import PageHeader from '../components/PageHeader.vue'

const router = useRouter()
const loading = ref(false)
const profile = ref(null)
const points = ref(null)
const ledger = ref([])
const form = reactive({ nickname: '', phone: '' })
const pwd = reactive({ oldPassword: '', newPassword: '' })

const links = [
  { path: '/member', label: '会员', icon: '★' },
  { path: '/coupons', label: '领券', icon: '券' },
  { path: '/points-mall', label: '积分商城', icon: '礼' },
  { path: '/invoices', label: '发票', icon: '票' },
  { path: '/wallet', label: '钱包', icon: '￥' },
  { path: '/brand-follows', label: '品牌关注', icon: '牌' },
  { path: '/shop-follows', label: '店铺关注', icon: '店' },
  { path: '/compare', label: '商品对比', icon: '比' },
  { path: '/service', label: '客户服务', icon: '服' },
  { path: '/notifications', label: '消息', icon: '✉' },
  { path: '/product-alerts', label: '到货降价', icon: '铃' },
  { path: '/birthday-calendar', label: '生日日历', icon: '礼' }
]

const avatarLetter = computed(() => {
  const n = profile.value?.nickname || profile.value?.username || '?'
  return n.slice(0, 1).toUpperCase()
})

const tierLabel = computed(() => {
  const t = points.value?.tier ?? 'NORMAL'
  const rate = points.value?.earnRate ?? 1
  return `${t} ×${rate}`
})

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  loading.value = true
  try {
    profile.value = await http.get('/users/me')
    form.nickname = profile.value.nickname
    form.phone = profile.value.phone || ''
    points.value = await http.get('/users/points')
    ledger.value = await http.get('/users/points/ledger')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
})

const phoneRe = /^1[3-9]\d{9}$/

async function save() {
  if (form.phone && !phoneRe.test(form.phone.trim())) {
    ElMessage.warning('请输入正确的 11 位手机号')
    return
  }
  try {
    await http.put('/users/me', { nickname: form.nickname, phone: form.phone?.trim() || '' })
    ElMessage.success('已更新')
    profile.value = await http.get('/users/me')
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  }
}

async function changePwd() {
  await http.put('/users/me/password', pwd)
  ElMessage.success('密码已更新')
  pwd.oldPassword = ''
  pwd.newPassword = ''
}

function logout() {
  clearAuth()
  router.push('/login')
}
</script>

<style scoped>
.profile-hero {
  padding: 32px 24px;
  border-radius: var(--hc-radius);
  background: var(--hc-gradient-brand);
  color: #fff;
  text-align: center;
  margin-bottom: 20px;
  box-shadow: 0 12px 36px rgba(194, 76, 0, 0.12);
}

.profile-avatar {
  width: 72px;
  height: 72px;
  margin: 0 auto 16px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  border: 3px solid rgba(255, 255, 255, 0.5);
  font-size: 28px;
  font-weight: 800;
  display: grid;
  place-items: center;
}

.profile-name {
  margin: 0 0 4px;
  font-size: 22px;
  font-weight: 700;
}

.profile-user {
  margin: 0 0 20px;
  opacity: 0.85;
  font-size: 14px;
}

.profile-points .balance {
  font-size: 36px;
  font-weight: 800;
  letter-spacing: -0.03em;
}

.profile-points .unit {
  margin-left: 6px;
  font-size: 14px;
  opacity: 0.9;
}

.link-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.link-tile {
  border: none;
  cursor: pointer;
  padding: 16px 8px;
  border-radius: 12px;
  background: var(--hc-primary-soft);
  color: var(--hc-primary-dark);
  font-weight: 600;
  font-size: 13px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  transition: background 0.15s ease, transform 0.15s ease;
}

.link-tile:hover {
  background: var(--hc-primary-soft);
  transform: translateY(-2px);
}

.link-icon {
  font-size: 18px;
  line-height: 1;
}

.logout-hint {
  margin: 0 0 12px;
  font-size: 13px;
  color: var(--hc-muted);
}
</style>