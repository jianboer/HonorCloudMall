<template>
  <div class="login-shell">
    <div class="login-panel">
      <p class="badge">商家工作台</p>
      <h1>商家中心</h1>
      <p class="hint">管理本店商品、订单与营销 · merchant1 / 123456</p>
    </div>
    <el-card class="login-card">
      <h2>商家登录</h2>
      <el-form :model="form" label-position="top">
        <el-form-item label="用户名">
          <el-input v-model="form.username" size="large" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password size="large" />
        </el-form-item>
        <el-button type="primary" size="large" style="width:100%" @click="login" :loading="loading">
          登录
        </el-button>
      </el-form>
    </el-card>
  </div>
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
    if (data.userId != null) localStorage.setItem('userId', String(data.userId))
    if (data.username) localStorage.setItem('username', data.username)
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
.login-shell {
  min-height: 100vh;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 48px;
  padding: 24px;
  background: linear-gradient(135deg, var(--hc-soft), var(--hc-bg));
}

.login-panel {
  color: var(--hc-text);
  max-width: 360px;
}

.login-panel h1 {
  margin: 8px 0 12px;
  font-size: 36px;
  font-weight: 800;
}

.badge {
  display: inline-block;
  margin: 0;
  padding: 6px 14px;
  border-radius: 999px;
  background: var(--hc-soft);
  font-size: 13px;
}

.hint {
  color: var(--hc-muted);
  opacity: 0.85;
  line-height: 1.6;
}

.login-card {
  width: 100%;
  max-width: 400px;
  padding: 12px;
}

.login-card h2 {
  margin: 0 0 20px;
}
</style>