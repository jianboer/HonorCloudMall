<template>
  <el-card v-loading="loading" style="max-width:520px">
    <h3>个人中心</h3>
    <el-form v-if="profile" :model="form" label-width="80px">
      <el-form-item label="用户名">{{ profile.username }}</el-form-item>
      <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
      <el-form-item label="手机"><el-input v-model="form.phone" /></el-form-item>
      <el-button type="primary" @click="save">保存</el-button>
    </el-form>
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
const form = reactive({ nickname: '', phone: '' })

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  profile.value = await http.get('/users/me')
  form.nickname = profile.value.nickname
  form.phone = profile.value.phone || ''
})

async function save() {
  await http.put('/users/me', form)
  ElMessage.success('已更新')
}
</script>