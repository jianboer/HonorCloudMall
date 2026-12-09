<template>
  <el-card class="card" shadow="hover">
    <h2>买家登录</h2>
    <el-form :model="form" @submit.prevent>
      <el-form-item label="用户名"><el-input v-model="form.username" /></el-form-item>
      <el-form-item label="密码"><el-input v-model="form.password" type="password" show-password /></el-form-item>
      <el-button type="primary" @click="login" :loading="loading">登录</el-button>
      <el-button @click="register" :loading="loading">注册</el-button>
      <el-button link type="primary" @click="resetPwd">忘记密码</el-button>
    </el-form>
  </el-card>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: 'buyer1', password: '123456' })

async function login() {
  loading.value = true
  try {
    const data = await http.post('/auth/login', form)
    localStorage.setItem('token', data.token)
    if (data.refreshToken) localStorage.setItem('refresh_token', data.refreshToken)
    const offline = JSON.parse(localStorage.getItem('offline_cart') || '[]')
    if (offline.length) {
      await http.post('/trade/cart/merge', { lines: offline })
      localStorage.removeItem('offline_cart')
    }
    ElMessage.success('登录成功')
    router.push('/')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function resetPwd() {
  const { value: username } = await ElMessageBox.prompt('请输入用户名', '重置密码')
  const { value: newPassword } = await ElMessageBox.prompt('新密码', '重置密码', { inputType: 'password' })
  await http.post('/auth/reset-password', { username, newPassword })
  ElMessage.success('密码已重置')
}

async function register() {
  loading.value = true
  try {
    const data = await http.post('/auth/register', { ...form, nickname: form.username })
    localStorage.setItem('token', data.token)
    if (data.refreshToken) localStorage.setItem('refresh_token', data.refreshToken)
    ElMessage.success('注册并登录成功')
    router.push('/')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.card { max-width: 420px; margin: 40px auto; }
</style>