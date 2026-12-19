<template>
  <main class="login-shell">
    <div class="login-wrap">
      <section class="poster">
        <div class="brand">
          <img src="/cloud.svg" width="46" alt="" />荣耀云商城<span
            >商家中心</span
          >
        </div>
        <h1>店铺经营，<br />从这里开始<span>。</span></h1>
        <p>管理商品、跟进发货，及时回应每一条评价。</p>
        <svg class="storefront" viewBox="0 0 480 235" aria-hidden="true">
          <defs>
            <linearGradient id="roof" x2="0" y2="1">
              <stop stop-color="#ff963b" />
              <stop offset="1" stop-color="var(--hc-accent)" />
            </linearGradient>
            <linearGradient id="box">
              <stop stop-color="#ffc280" />
              <stop offset="1" stop-color="#ff923a" />
            </linearGradient>
          </defs>
          <ellipse
            cx="231"
            cy="218"
            rx="218"
            ry="12"
            fill="#f2a76e"
            opacity=".23"
          />
          <rect
            x="104"
            y="61"
            width="248"
            height="155"
            rx="12"
            fill="#f6b176"
          />
          <rect x="95" y="56" width="248" height="160" rx="12" fill="#fffaf3" />
          <rect x="112" y="103" width="126" height="91" rx="9" fill="#ffe0be" />
          <path
            d="M123 177l39-57m-18 61 38-55"
            stroke="#fff5eb"
            stroke-width="9"
            stroke-linecap="round"
          />
          <rect x="254" y="111" width="69" height="105" rx="7" fill="#ffb573" />
          <rect x="262" y="119" width="53" height="88" rx="4" fill="#ffebd6" />
          <circle cx="272" cy="169" r="4" fill="var(--hc-primary)" />
          <path
            d="M77 76 104 23Q107 17 114 17H326Q333 17 336 23L364 76Z"
            fill="url(#roof)"
          />
          <path
            d="M118 76 140 17H171L159 76ZM200 76 204 17H237L241 76ZM282 76 270 17H302L323 76Z"
            fill="#fff7ea"
          />
          <path
            v-for="n in 7"
            :key="n"
            :transform="'translate(' + (77 + (n - 1) * 41) + ' 75)'"
            d="M0 0h41v7a20.5 20.5 0 0 1-41 0Z"
            :fill="n % 2 ? 'var(--hc-accent)' : '#ffe6cb'"
          />
          <rect
            x="29"
            y="141"
            width="106"
            height="76"
            rx="7"
            fill="url(#box)"
          />
          <path d="M29 155H135" stroke="#d97528" stroke-width="2" />
          <path d="M73 141H91V173L82 167L73 173Z" fill="#fff4dc" />
          <path d="M43 198h26" stroke="#fff4dc" stroke-width="5" />
          <path d="M340 144H416L427 217H329Z" fill="url(#roof)" />
          <path
            d="M359 154v-14a19 19 0 0 1 38 0v14"
            fill="none"
            stroke="#af4812"
            stroke-width="5"
            stroke-linecap="round"
          />
          <path
            d="M366 182q12 16 24 0"
            fill="none"
            stroke="white"
            stroke-width="5"
            stroke-linecap="round"
          />
          <path
            d="M418 26l5 15 15 5-15 5-5 15-5-15-15-5 15-5ZM38 73l3 10 10 3-10 3-3 10-3-10-10-3 10-3Z"
            fill="#ffab49"
          />
        </svg>
      </section>
      <section class="login-card" aria-labelledby="login-title">
        <div class="badge"><Store :size="22" /></div>
        <h2 id="login-title">商家登录</h2>
        <p>使用商家或管理员账号进入工作台</p>
        <form @submit.prevent="login" @input="error = ''">
          <label for="account">用户名</label>
          <div class="field">
            <UserRound :size="19" /><input
              id="account"
              ref="userField"
              v-model="username"
              autocomplete="username"
              placeholder="请输入用户名"
              :disabled="loading"
            />
          </div>
          <label for="password">密码</label>
          <div class="field">
            <LockKeyhole :size="19" /><input
              id="password"
              ref="passwordField"
              v-model="password"
              autocomplete="current-password"
              :type="show ? 'text' : 'password'"
              placeholder="请输入密码"
              :disabled="loading"
            /><button
              type="button"
              class="eye"
              :aria-label="show ? '隐藏密码' : '显示密码'"
              @click="show = !show"
            >
              <EyeOff v-if="show" :size="19" /><Eye v-else :size="19" />
            </button>
          </div>
          <p v-if="error" role="alert">{{ error }}</p>
          <button type="submit" class="submit" :disabled="loading">
            {{ loading ? '正在登录…' : '登录' }}<ArrowRight :size="18" />
          </button>
        </form>
      </section>
    </div>
  </main>
</template>
<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  Store,
  UserRound,
  LockKeyhole,
  Eye,
  EyeOff,
  ArrowRight,
} from '@lucide/vue'
import http, { setMerchantShopId } from '../api'
const router = useRouter(),
  route = useRoute()
const username = ref(''),
  password = ref(''),
  show = ref(false),
  loading = ref(false),
  error = ref(''),
  userField = ref(),
  passwordField = ref()
async function login() {
  if (loading.value) return
  if (!username.value.trim() || !password.value.trim()) {
    error.value = '请填写用户名和密码'
    const field = username.value.trim() ? passwordField : userField
    field.value.focus()
    return
  }
  loading.value = true
  error.value = ''
  try {
    const data = await http.post('/auth/login', {
      username: username.value.trim(),
      password: password.value,
    })
    if (!['MERCHANT', 'ADMIN'].includes(data?.role))
      throw Error('该账号没有商家权限，请使用商家或管理员账号')
    if (!data.token) throw Error('未获取到登录信息，请重试')
    if (String(data.userId) !== localStorage.getItem('userId'))
      setMerchantShopId(null)
    localStorage.removeItem('merchant_menu_paths')
    localStorage.setItem('merchant_token', data.token)
    for (const [key, value] of Object.entries({
      merchant_refresh_token: data.refreshToken,
      userId: data.userId,
      username: data.username,
    })) {
      if (value != null && value !== '')
        localStorage.setItem(key, String(value))
      else localStorage.removeItem(key)
    }
    const next = route.query.next
    const target =
      typeof next === 'string' &&
      /^\/(?!\/)/.test(next) &&
      router
        .getRoutes()
        .some((r) => r.path !== '/login' && r.path === next.split(/[?#]/)[0])
        ? next
        : '/'
    await router.replace(target)
  } catch (e) {
    error.value =
      e.message === 'Network Error'
        ? '无法连接商城，请稍后重试'
        : e.message || '登录失败，请重试'
  } finally {
    loading.value = false
  }
}
</script>
<style scoped>
.login-shell {
  display: grid;
  min-height: 100vh;
  place-items: center;
  box-sizing: border-box;
  padding: 54px 6%;
  background:
    radial-gradient(ellipse at 19% 55%, #ffe0c1, transparent 60%),
    linear-gradient(112deg, #fff3e6, #fffaf4);
}
.login-wrap {
  display: grid;
  grid-template-columns: 1fr minmax(390px, 440px);
  align-items: center;
  gap: 9%;
  width: min(1080px, 100%);
}
.brand,
.field,
.eye,
.submit {
  display: flex;
  align-items: center;
  gap: 10px;
}
.brand {
  font-size: 22px;
  font-weight: 800;
  white-space: nowrap;
}
.brand span {
  font-weight: 500;
  font-size: 15px;
  padding-left: 14px;
  border-left: 1px solid #dbbda6;
  color: #845337;
}
h1 {
  font-size: clamp(38px, 4.4vw, 62px);
  letter-spacing: 0.02em;
  line-height: 1.24;
  margin: 40px 0 14px;
  color: #482815;
}
h1 span {
  color: var(--hc-primary);
}
p {
  font-size: 15px;
  line-height: 1.7;
  color: #765c4a;
  margin: 0;
}
.storefront {
  width: 100%;
  max-width: 450px;
  margin-top: 28px;
  display: block;
}
.login-card {
  border-radius: 22px;
  padding: 40px;
  background: var(--hc-surface);
  box-shadow: 0 22px 60px #813c0915;
  border: 1px solid var(--hc-line);
}
.badge {
  background: var(--hc-soft);
  color: var(--hc-strong);
  width: 46px;
  height: 46px;
  display: grid;
  place-items: center;
  border-radius: 14px;
}
h2 {
  font-size: 29px;
  margin: 18px 0 6px;
}
form {
  margin-top: 30px;
}
label {
  display: block;
  font-size: 15px;
  font-weight: 600;
  margin: 20px 0 9px;
}
.field {
  border: 1px solid #d9d4d0;
  border-radius: 10px;
  padding: 0 14px;
  color: var(--hc-muted);
}
.field:focus-within {
  border-color: var(--hc-primary);
  box-shadow: 0 0 0 3px var(--hc-soft);
}
.field input {
  height: 48px;
  flex: 1;
  min-width: 0;
  border: none;
  outline: none;
  background: transparent;
  font-size: 16px;
  color: var(--hc-text);
}
button {
  cursor: pointer;
  border: none;
}
.eye {
  padding: 8px 0;
  background: none;
  color: inherit;
}
.submit {
  width: 100%;
  justify-content: center;
  background: linear-gradient(110deg, var(--hc-primary), var(--hc-strong));
  color: white;
  border-radius: 10px;
  height: 48px;
  margin-top: 28px;
  font-weight: 600;
  font-size: 16px;
}
.submit:hover {
  background: var(--hc-strong);
}
.submit:disabled {
  opacity: 0.7;
}
p[role='alert'] {
  margin-top: 12px;
  color: #ad2419;
}
@media (max-width: 820px) {
  .login-wrap {
    display: block;
    max-width: 440px;
  }
  .poster > *:not(.brand) {
    display: none;
  }
  .brand {
    margin-bottom: 20px;
  }
  .login-card {
    padding: 24px;
  }
  .login-shell {
    padding: 48px 16px 80px;
  }
}
</style>
