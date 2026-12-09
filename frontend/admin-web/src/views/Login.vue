<template>
  <div class="login-shell">
    <div class="login-panel">
      <p class="badge">平台管理</p>
      <h1>Honor Admin</h1>
      <p class="hint">微服务商城运营后台 · admin / 123456</p>
    </div>
    <el-card class="login-card">
      <h2>管理员登录</h2>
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
const form = reactive({ username: 'admin', password: '123456' })

async function login() {
  loading.value = true
  try {
    const data = await http.post('/auth/login', form)
    if (data.role !== 'ADMIN') throw new Error('需要管理员账号')
    localStorage.setItem('admin_token', data.token)
    if (data.refreshToken) localStorage.setItem('admin_refresh_token', data.refreshToken)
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
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 48px;
  padding: 24px;
  background: linear-gradient(135deg, #0f172a 0%, #1e3a5f 50%, #0f172a 100%);
}

.login-panel {
  color: #fff;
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
  background: rgba(59, 130, 246, 0.25);
  font-size: 13px;
}

.hint {
  color: #94a3b8;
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