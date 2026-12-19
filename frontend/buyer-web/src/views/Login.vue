<template>
  <div class="login-page">
    <div class="login-hero">
      <router-link class="login-badge" to="/"><img src="/store/cloud.svg" alt="" width="30"/> 荣耀云商城</router-link>
      <h1>欢迎回来</h1>
      <p class="login-desc">登录后管理订单、收藏好物，查看专属推荐。</p>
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
import http, { saveAuthSession } from '../api'

const router = useRouter()
function afterLogin() {
  const code = router.currentRoute.value.query.groupCode
  return router.push(typeof code === 'string' && code ? {path:'/group-buy',query:{code}} : '/')
}
const loading = ref(false)
const form = reactive({ username: 'buyer1', password: '123456' })

async function login() {
  loading.value = true
  try {
    const data = await http.post('/auth/login', form)
    saveAuthSession(data)
    const offline = JSON.parse(localStorage.getItem('offline_cart') || '[]')
    if (offline.length) {
      await http.post('/trade/cart/merge', { lines: offline })
      localStorage.removeItem('offline_cart')
    }
    ElMessage.success('登录成功')
    afterLogin()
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
    saveAuthSession(data)
    ElMessage.success('注册并登录成功')
    afterLogin()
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
  background:var(--hc-bg);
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
  display: inline-flex;
  align-items:center;
  gap:8px;
  text-decoration:none;
  margin: 0;
  padding: 6px 12px;
  border-radius: 999px;
  background: var(--hc-primary-soft);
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
