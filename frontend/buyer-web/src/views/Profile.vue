<template>
  <section v-loading="loading">
    <header class="account-heading">
      <h1>个人资料</h1>
      <el-button link @click="logout"><LogOut :size="16" />退出登录</el-button>
    </header>
    <el-empty v-if="!loading && !profile" description="资料加载失败"
      ><el-button @click="load">重试</el-button></el-empty
    >
    <template v-if="profile">
      <div class="account-hero">
        <div class="initial">{{ avatarLetter }}</div>
        <div class="identity">
          <h2>{{ profile.nickname || profile.username }}</h2>
          <span>@{{ profile.username }}</span>
        </div>
        <router-link to="/member"
          ><Crown :size="18" />{{ tierLabel }}</router-link
        >
        <router-link to="/points-mall"
          ><b>{{ points?.balance ?? '—' }}</b
          >积分 ›</router-link
        >
      </div>
      <div class="account-box shortcuts">
        <router-link v-for="[path, label, icon] in links" :key="path" :to="path"
          ><component :is="icon" :size="23" />{{ label }}</router-link
        >
      </div>
      <div class="account-box">
        <header class="account-heading">
          <h2>基本资料</h2>
          <el-button plain round @click="editPassword = true"
            ><LockKeyhole :size="15" />修改密码</el-button
          >
        </header>
        <el-form :model="form" label-position="top" @submit.prevent="save">
          <div class="fields">
            <el-form-item label="昵称"
              ><el-input v-model="form.nickname" placeholder="填写昵称"
            /></el-form-item>
            <el-form-item label="手机"
              ><el-input
                v-model="form.phone"
                maxlength="11"
                placeholder="11 位手机号"
            /></el-form-item>
          </div>
          <el-button type="primary" round native-type="submit" :loading="saving"
            >保存资料</el-button
          >
        </el-form>
      </div>
      <div class="account-box">
        <header class="account-heading">
          <h2>积分流水</h2>
          <router-link to="/points-mall">去积分商城 →</router-link>
        </header>
        <el-table
          :data="ledger.slice((page - 1) * 6, page * 6)"
          empty-text="暂无积分记录"
        >
          <el-table-column label="积分变动" width="120"
            ><template #default="{ row }"
              ><b :class="row.delta > 0 ? 'gain' : 'loss'"
                >{{ row.delta > 0 ? '+' : '' }}{{ row.delta }}</b
              ></template
            ></el-table-column
          >
          <el-table-column prop="reason" label="说明" />
          <el-table-column label="关联单号"
            ><template #default="{ row }">{{
              row.refNo || '—'
            }}</template></el-table-column
          >
        </el-table>
        <el-pagination
          v-if="ledger.length > 6"
          v-model:current-page="page"
          :page-size="6"
          :total="ledger.length"
          layout="prev,pager,next"
        />
      </div>
    </template>
    <el-dialog
      v-model="editPassword"
      title="修改密码"
      width="420px"
      align-center
      @closed="resetPwd"
    >
      <el-form label-position="top" @submit.prevent="changePwd">
        <el-form-item label="原密码"
          ><el-input
            v-model="pwd.oldPassword"
            type="password"
            autocomplete="current-password"
            show-password
        /></el-form-item>
        <el-form-item label="新密码"
          ><el-input
            v-model="pwd.newPassword"
            type="password"
            autocomplete="new-password"
            show-password
        /></el-form-item>
        <el-form-item label="确认新密码"
          ><el-input
            v-model="confirmPwd"
            type="password"
            autocomplete="new-password"
            show-password
        /></el-form-item>
        <el-button type="primary" :loading="changing" native-type="submit"
          >更新密码</el-button
        >
      </el-form>
    </el-dialog>
  </section>
</template>
<script setup>
import {
  Crown,
  LockKeyhole,
  LogOut,
  Package,
  Wallet,
  Ticket,
  Gift,
  Scale,
  CalendarDays,
} from '@lucide/vue'

import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { clearAuth } from '../api'

const router = useRouter()
const loading = ref(false)
const profile = ref(null)
const points = ref(null)
const ledger = ref([])
const form = reactive({ nickname: '', phone: '' })
const pwd = reactive({ oldPassword: '', newPassword: '' })

const links = [
  ['/orders', '我的订单', Package],
  ['/wallet', '钱包', Wallet],
  ['/coupons', '领券中心', Ticket],
  ['/points-mall', '积分商城', Gift],
  ['/compare', '商品对比', Scale],
  ['/birthday-calendar', '生日日历', CalendarDays],
]
const saving = ref(false),
  changing = ref(false),
  editPassword = ref(false),
  confirmPwd = ref(''),
  page = ref(1)
const avatarLetter = computed(() => {
  const n = profile.value?.nickname || profile.value?.username || '?'
  return n.slice(0, 1).toUpperCase()
})

const tierLabel = computed(() => {
  const t = points.value?.tier ?? 'NORMAL'
  const rate = points.value?.earnRate ?? 1
  return (
    ({ NORMAL: '普通会员', SILVER: '银卡会员', GOLD: '金卡会员' }[t] || t) +
    ' · ' +
    rate +
    ' 倍积分'
  )
})

onMounted(load)
async function load() {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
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
}

const phoneRe = /^1[3-9]\d{9}$/

async function save() {
  if (form.phone && !phoneRe.test(form.phone.trim())) {
    ElMessage.warning('请输入正确的 11 位手机号')
    return
  }
  if (saving.value) return
  saving.value = true
  try {
    await http.put('/users/me', {
      nickname: form.nickname,
      phone: form.phone?.trim() || '',
    })
    ElMessage.success('已更新')
    profile.value = await http.get('/users/me')
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    saving.value = false
  }
}

function resetPwd() {
  pwd.oldPassword = ''
  pwd.newPassword = ''
  confirmPwd.value = ''
}
async function changePwd() {
  if (changing.value) return
  if (!pwd.oldPassword || !pwd.newPassword)
    return ElMessage.warning('请填写原密码和新密码')
  if (pwd.newPassword !== confirmPwd.value)
    return ElMessage.warning('两次输入的新密码不一致')
  changing.value = true
  try {
    await http.put('/users/me/password', pwd)
    editPassword.value = false
    ElMessage.success('密码已更新')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    changing.value = false
  }
}
function logout() {
  clearAuth()
  router.push('/login')
}
</script>
