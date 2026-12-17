<template>
  <div class="login-page">
    <div class="login-hero">
      <p class="login-badge">HonorCloudMall</p>
      <h1>欢迎来到云商城</h1>
      <p class="login-desc">微服务架构下的 B2B2C 购物体验 · 演示账号 buyer1 / 123456</p>
    </div>
    <el-card class="login-card" shadow="never">
      <h2>买家登录</h2>
      <el-form :model="form" label-position="top" @submit.prevent>
        <el-form-item label="用户名">
          <el-input v-model="form.username" size="large" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password size="large" placeholder="请输入密码" />
        </el-form-item>
        <div class="login-actions">
          <el-button type="primary" size="large" @click="login" :loading="loading">登录</el-button>
          <el-button size="large" @click="register" :loading="loading">注册</el-button>
        </div>
        <el-button link type="primary" @click="resetPwd">忘记密码</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api'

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
.login-page {
  min-height: 100vh;
  padding: 48px 24px;
  box-sizing: border-box;
  background:
    radial-gradient(ellipse 80% 50% at 20% 20%, rgba(37, 99, 235, 0.15), transparent),
    radial-gradient(ellipse 60% 40% at 90% 80%, rgba(124, 58, 237, 0.12), transparent),
    var(--hc-bg);
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 40px;
  align-items: center;
}

@media (max-width: 900px) {
  .login-page {
    grid-template-columns: 1fr;
  }
  .login-hero {
    text-align: center;
  }
}

.login-hero h1 {
  margin: 12px 0;
  font-size: 32px;
  font-weight: 800;
  letter-spacing: -0.03em;
}

.login-badge {
  display: inline-block;
  margin: 0;
  padding: 6px 12px;
  border-radius: 999px;
  background: linear-gradient(135deg, #eff6ff, #ede9fe);
  color: var(--hc-primary);
  font-size: 13px;
  font-weight: 600;
}

.login-desc {
  color: var(--hc-muted);
  line-height: 1.6;
  max-width: 400px;
}

.login-card {
  max-width: 420px;
  width: 100%;
  justify-self: end;
  padding: 8px;
}

.login-card h2 {
  margin: 0 0 20px;
  font-size: 22px;
}

.login-actions {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
}

.login-actions .el-button {
  flex: 1;
}
</style>