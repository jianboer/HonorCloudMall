<template>
  <el-card class="card">
    <h2>商家登录</h2>
    <el-form :model="form">
      <el-form-item label="用户名"><el-input v-model="form.username" /></el-form-item>
      <el-form-item label="密码"><el-input v-model="form.password" type="password" show-password /></el-form-item>
      <el-button type="primary" @click="login" :loading="loading">登录</el-button>
    </el-form>
    <p class="hint">演示账号 merchant1 / 123456</p>
  </el-card>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: 'merchant1', password: '123456' })

async function login() {
  loading.value = true
  try {
    const data = await http.post('/auth/login', form)
    if (data.role !== 'MERCHANT' && data.role !== 'ADMIN') throw new Error('需要商家账号')
    localStorage.setItem('merchant_token', data.token)
    if (data.refreshToken) localStorage.setItem('merchant_refresh_token', data.refreshToken)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.card { max-width: 420px; margin: 80px auto; }
.hint { color: #909399; font-size: 13px; margin-top: 12px; }
</style>