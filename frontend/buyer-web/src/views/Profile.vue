<template>
  <el-card v-loading="loading" style="max-width:520px">
    <h3>个人中心</h3>
    <el-form v-if="profile" :model="form" label-width="80px">
      <el-form-item label="用户名">{{ profile.username }}</el-form-item>
      <el-form-item label="积分">{{ points?.balance ?? 0 }}（{{ points?.tier ?? 'NORMAL' }} ×{{ points?.earnRate ?? 1 }}）</el-form-item>
      <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
      <el-form-item label="手机"><el-input v-model="form.phone" /></el-form-item>
      <el-button type="primary" @click="save">保存</el-button>
      <el-button @click="router.push('/member')">会员中心</el-button>
      <el-button @click="router.push('/coupons')">领券中心</el-button>
      <el-button @click="router.push('/invoices')">我的发票</el-button>
      <el-button @click="router.push('/notifications')">消息中心</el-button>
    </el-form>
    <el-divider />
    <h4>积分流水</h4>
    <el-table :data="ledger" size="small">
      <el-table-column prop="delta" label="变动" width="80" />
      <el-table-column prop="reason" label="说明" />
      <el-table-column prop="refNo" label="关联单号" width="160" />
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const profile = ref(null)
const points = ref(null)
const ledger = ref([])
const form = reactive({ nickname: '', phone: '' })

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

async function save() {
  await http.put('/users/me', form)
  ElMessage.success('已更新')
}
</script>