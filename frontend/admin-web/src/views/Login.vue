<template>
  <main class="login-shell">
    <svg
      v-for="corner in ['start', 'end']"
      :key="corner"
      :class="corner"
      viewBox="0 0 410 410"
      aria-hidden="true"
      focusable="false"
    >
      <g
        transform="translate(62 57) rotate(45)"
        stroke="#cad3e1"
        fill="none"
        stroke-width="1.2"
      >
        <rect
          v-for="r in [75, 110, 145, 180, 215]"
          :key="r"
          :x="-r"
          :y="-r"
          :width="2 * r"
          :height="2 * r"
          rx="46"
        />
        <g fill="var(--hc-accent)" stroke="none">
          <circle cx="215" cy="46" r="4" />
          <circle cx="110" cy="-12" r="3" />
        </g>
      </g>
    </svg>
    <section class="login-card" aria-labelledby="title">
      <div class="logo">
        <img src="/cloud.svg" alt="" width="62" />荣耀云商城
      </div>
      <h1 id="title">管理员登录</h1>
      <p>使用管理员账号进入控制台</p>
      <form @submit.prevent="login" @input="error = ''">
        <label for="account">用户名</label>
        <div class="field">
          <UserRound /><input
            id="account"
            ref="account"
            v-model="username"
            autocomplete="username"
            placeholder="请输入用户名"
            :disabled="loading"
          />
        </div>
        <label for="password">密码</label>
        <div class="field">
          <LockKeyhole /><input
            id="password"
            ref="secret"
            v-model="password"
            autocomplete="current-password"
            :type="visible ? 'text' : 'password'"
            placeholder="请输入密码"
            :disabled="loading"
          /><button
            type="button"
            :aria-label="visible ? '隐藏密码' : '显示密码'"
            @click="visible = !visible"
          >
            <EyeOff v-if="visible" /><Eye v-else />
          </button>
        </div>
        <p v-if="error" role="alert">{{ error }}</p>
        <button class="submit" type="submit" :disabled="loading">
          {{ loading ? '登录中…' : '登录' }}<ArrowRight v-if="!loading" />
        </button>
      </form>
    </section>
  </main>
</template>
<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { UserRound, LockKeyhole, Eye, EyeOff, ArrowRight } from '@lucide/vue'
import http from '../api'
const router = useRouter()
const loading = ref(false),
  visible = ref(false),
  error = ref('')
const username = ref(''),
  password = ref(''),
  account = ref(null),
  secret = ref(null)
async function login() {
  if (loading.value) return
  const name = username.value.trim()
  if (!name || !password.value.trim()) {
    error.value = !name ? '请输入用户名' : '请输入密码'
    const field = name ? secret : account
    field.value.focus()
    return
  }
  loading.value = true
  error.value = ''
  try {
    const data = await http.post('/auth/login', {
      username: name,
      password: password.value,
    })
    if (data?.role !== 'ADMIN') throw Error('请使用管理员账号登录')
    if (!data.token) throw Error('未获得登录信息，请重新登录')
    localStorage.removeItem('admin_menu_paths')
    localStorage.setItem('admin_token', data.token)
    if (data.refreshToken)
      localStorage.setItem('admin_refresh_token', data.refreshToken)
    else localStorage.removeItem('admin_refresh_token')
    await router.replace('/')
  } catch (e) {
    error.value =
      e.message === 'Network Error'
        ? '无法连接商城，请检查网络后重试'
        : e.message || '登录失败，请重试'
  } finally {
    loading.value = false
  }
}
</script>
<style scoped>
.login-shell {
  position: relative;
  isolation: isolate;
  overflow: hidden;
  min-height: 100vh;
  min-height: 100dvh;
  box-sizing: border-box;
  display: grid;
  place-items: center;
  background: #f3f5f9;
  padding: 44px 18px;
  color: #191d27;
}
.start,
.end {
  position: absolute;
  width: min(31vw, 448px);
  pointer-events: none;
  z-index: -1;
}
.start {
  top: 0;
  left: 0;
}
.end {
  bottom: 0;
  right: 0;
  transform: rotate(180deg);
}
.login-card {
  box-sizing: border-box;
  width: min(100%, 480px);
  background: white;
  border-radius: 22px;
  padding: 36px 38px 38px;
  border: 1px solid #dee3eb;
  box-shadow:
    0 15px 40px #25395812,
    0 4px 12px #25395807;
  text-align: center;
}
.logo,
.field,
button {
  display: flex;
  align-items: center;
  gap: 12px;
}
.logo {
  justify-content: center;
  font-size: 29px;
  font-weight: 800;
  letter-spacing: 0.5px;
  padding-bottom: 28px;
  border-bottom: 1px solid #e3e7ee;
}
h1 {
  font-size: 32px;
  line-height: 1.3;
  margin: 28px 0 8px;
}
p {
  margin: 0;
  color: #596171;
  font-size: 16px;
  line-height: 1.6;
}
label {
  display: block;
  text-align: left;
  font-size: 16px;
  font-weight: 600;
  margin: 24px 0 9px;
}
.field {
  padding: 0 14px;
  border: 1px solid #cfd5df;
  border-radius: 9px;
  color: #717988;
  background: white;
}
.field:focus-within {
  border-color: var(--hc-accent);
  box-shadow: 0 0 0 3px var(--hc-soft);
}
.field input {
  width: 0;
  flex: 1;
  color: #191d27;
  height: 48px;
  background: none;
  border: none;
  outline: none;
  font: inherit;
  padding: 0;
}
.field input::placeholder {
  color: #818896;
}
button {
  cursor: pointer;
  justify-content: center;
  border: 0;
  background: none;
  color: inherit;
  padding: 0;
}
.field button {
  height: 42px;
  width: 32px;
  margin-right: -6px;
}
.field button:hover {
  color: var(--hc-primary);
}
svg:not(.start, .end) {
  width: 21px;
  height: 21px;
  stroke-width: 1.8;
}
.submit {
  margin-top: 32px;
  width: 100%;
  height: 52px;
  border-radius: 10px;
  font-size: 18px;
  color: white;
  font-weight: 600;
  background: var(--hc-primary);
}
.submit:hover {
  background: var(--hc-strong);
}
.submit:disabled {
  opacity: 0.7;
  cursor: wait;
}
p[role='alert'] {
  font-size: 14px;
  color: #b42219;
  text-align: left;
  margin-top: 14px;
}
:global(.control.login-access) {
  border-radius: 28px;
  border: 1px solid #e0e4ec;
  box-shadow: 0 4px 14px #22334c12;
  gap: 7px;
  padding: 11px 16px;
}
@media (max-width: 700px) {
  .login-shell {
    padding: 78px 16px;
  }
  .login-card {
    padding: 26px 22px;
  }
  .logo {
    font-size: 24px;
    padding-bottom: 22px;
  }
  .logo img {
    width: 50px;
  }
  h1 {
    font-size: 27px;
    margin-top: 22px;
  }
  .start,
  .end {
    width: 46vw;
  }
}
</style>
