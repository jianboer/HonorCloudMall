<template>
  <main class="auth">
    <div class="wrap">
      <section class="poster">
        <RouterLink to="/" class="brand"
          ><img
            src="/store/cloud.svg"
            width="42"
            alt=""
          />荣耀云商城</RouterLink
        >
        <h1>好物随心选<br />心意准时到</h1>
        <p>从日常所需到生日好礼，让智能导购帮你选。</p>
        <div class="goods" aria-hidden="true">
          <StorePhoto
            v-for="name in ['手机', '耳机', '保温杯']"
            :key="name"
            :name="name"
          />
        </div>
      </section>
      <section class="account">
        <RouterLink to="/" class="back">← 返回商城</RouterLink>
        <h2>{{ titles[mode] }}</h2>
        <p>
          {{
            mode === 'reset'
              ? '已绑定手机的账号需填写手机号和验证码。'
              : mode === 'register'
                ? '注册成功后将自动登录。'
                : '登录后可同步购物车，查看订单与会员权益。'
          }}
        </p>
        <form @submit.prevent="submit" @input="error = ''">
          <fieldset :disabled="!!busy">
            <label
              >用户名<input
                v-model="username"
                autocomplete="username"
                :placeholder="
                  mode === 'register' ? '3 至 32 个字符' : '请输入用户名'
                "
            /></label>
            <template v-if="mode === 'reset'">
              <label
                >绑定手机号<input
                  v-model.trim="phone"
                  type="tel"
                  autocomplete="tel"
                  placeholder="未绑定可留空"
                  @input="hint = smsCode = ''"
              /></label>
              <div class="sms">
                <input
                  aria-label="短信验证码"
                  v-model.trim="smsCode"
                  autocomplete="one-time-code"
                  placeholder="短信验证码"
                /><button type="button" :disabled="!phone" @click="sendCode">
                  获取验证码
                </button>
              </div>
              <small role="status">{{ hint }}</small>
            </template>
            <label
              >{{ mode === 'reset' ? '新密码' : '密码' }}
              <span class="secret"
                ><input
                  v-model="password"
                  :type="visible ? 'text' : 'password'"
                  :autocomplete="
                    mode === 'login' ? 'current-password' : 'new-password'
                  "
                  :placeholder="
                    mode === 'login' ? '请输入密码' : '6 至 32 个字符'
                  " />
                <button
                  type="button"
                  :aria-label="visible ? '隐藏密码' : '显示密码'"
                  @click="visible = !visible"
                >
                  <EyeOff v-if="visible" :size="19" /><Eye
                    v-else
                    :size="19"
                  /></button></span
            ></label>
            <label v-if="mode !== 'login'"
              >确认密码<input
                v-model="confirm"
                type="password"
                autocomplete="new-password"
                placeholder="请再次输入密码"
            /></label>
            <p v-if="error" role="alert">{{ error }}</p>
            <div class="login-actions">
              <el-button
                type="primary"
                native-type="submit"
                size="large"
                :loading="busy === 'submit'"
                :disabled="!!busy"
                >{{ actions[mode] }}</el-button
              >
            </div>
            <div class="links">
              <button
                type="button"
                @click="change(mode === 'login' ? 'register' : 'login')"
              >
                {{ mode === 'login' ? '注册新账号' : '返回登录' }}</button
              ><button
                v-if="mode === 'login'"
                type="button"
                @click="change('reset')"
              >
                忘记密码？
              </button>
            </div>
          </fieldset>
        </form>
      </section>
    </div>
  </main>
</template>
<script setup>
import { ref } from 'vue'
import { Eye, EyeOff } from '@lucide/vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { saveAuthSession } from '../api'
import StorePhoto from '../components/StorePhoto.vue'
const router = useRouter()
const titles = {
  login: '欢迎回来',
  register: '创建买家账号',
  reset: '重置密码',
}
const actions = { login: '登录', register: '注册并登录', reset: '确认重置' }
const mode = ref('login'),
  busy = ref(''),
  error = ref(''),
  hint = ref('')
const username = ref(''),
  password = ref(''),
  confirm = ref(''),
  phone = ref(''),
  smsCode = ref(''),
  visible = ref(false)
function change(next) {
  mode.value = next
  password.value =
    confirm.value =
    phone.value =
    smsCode.value =
    hint.value =
    error.value =
      ''
  visible.value = false
}
async function sendCode() {
  if (busy.value || !phone.value) return
  busy.value = 'sms'
  error.value = hint.value = ''
  try {
    const data = await http.post('/auth/sms/send', { phone: phone.value })
    hint.value = data?.mockCode ? '演示验证码 ' + data.mockCode : '验证码已发送'
  } catch (e) {
    error.value = e.message
  } finally {
    busy.value = ''
  }
}
async function mergeCart() {
  try {
    const lines = JSON.parse(localStorage.getItem('offline_cart') || '[]')
    if (lines?.length) {
      await http.post('/trade/cart/merge', { lines })
      localStorage.removeItem('offline_cart')
    }
  } catch {
    ElMessage.warning('购物车未同步，本地记录已保留，请稍后重新登录。')
  }
}
async function submit() {
  if (busy.value) return
  const name = username.value.trim(),
    pwd = password.value
  if (!name || !pwd.trim()) {
    error.value = '请填写用户名和密码'
    return
  }
  if (mode.value === 'register' && (name.length < 3 || name.length > 32)) {
    error.value = '用户名需为 3 至 32 个字符'
    return
  }
  if (mode.value !== 'login') {
    if (pwd.length < 6 || pwd.length > 32) {
      error.value = '密码需为 6 至 32 个字符'
      return
    }
    if (pwd !== confirm.value) {
      error.value = '两次输入的密码不一致'
      return
    }
  }
  busy.value = 'submit'
  error.value = ''
  try {
    if (mode.value === 'reset') {
      await http.post('/auth/reset-password', {
        username: name,
        newPassword: pwd,
        phone: phone.value,
        smsCode: smsCode.value,
      })
      change('login')
      ElMessage.success('密码已重置，请使用新密码登录')
      return
    }
    const payload = { username: name, password: pwd }
    if (mode.value === 'register') payload.nickname = name
    const data = await http.post('/auth/' + mode.value, payload)
    if (!data?.token) throw new Error('未获取到登录信息，请重试')
    saveAuthSession(data)
    await mergeCart()
    ElMessage.success(mode.value === 'login' ? '登录成功' : '注册并登录成功')
    const code = router.currentRoute.value.query.groupCode
    await router.replace(
      typeof code === 'string' && code
        ? { path: '/group-buy', query: { code } }
        : '/',
    )
  } catch (e) {
    error.value =
      e.message === 'Network Error' ? '连接失败，请检查网络后重试' : e.message
  } finally {
    busy.value = ''
  }
}
</script>
<style scoped>
.auth {
  min-height: 100vh;
  background:
    radial-gradient(ellipse at 20% 36%, #ffe3c8, transparent 56%), #fff8f1;
  display: grid;
  place-items: center;
  padding: 48px 5%;
  box-sizing: border-box;
}
.wrap {
  width: min(1080px, 100%);
  display: grid;
  grid-template-columns: 1fr minmax(380px, 440px);
  gap: 7%;
  align-items: center;
}
.brand,
.secret,
.sms,
.links {
  display: flex;
  align-items: center;
  gap: 12px;
}
.brand {
  font-weight: 800;
  font-size: 22px;
  color: inherit;
  text-decoration: none;
}
h1 {
  font-size: clamp(40px, 5vw, 66px);
  line-height: 1.2;
  margin: 38px 0 14px;
  letter-spacing: 2px;
  color: #57280e;
}
p,
.back {
  color: #725c50;
  font-size: 14px;
  line-height: 1.65;
  text-decoration: none;
}
.poster p {
  font-size: 17px;
}
.goods {
  display: flex;
  align-items: center;
  gap: 3%;
  margin: 40px 0 14px;
}
.goods .store-photo {
  width: 30%;
  border: 6px solid white;
  box-sizing: border-box;
  border-radius: 20%;
  box-shadow: 0 16px 32px #9f470f19;
  transform: rotate(-8deg);
  background-color: white;
}
.goods .store-photo:nth-child(2) {
  transform: translateY(-12%);
}
.goods .store-photo:last-child {
  transform: rotate(8deg);
}
.account {
  padding: 34px 38px;
  background: white;
  box-shadow: 0 20px 60px #97421b12;
  border-radius: 20px;
}
h2 {
  margin: 24px 0 6px;
  font-size: 28px;
}
.account p {
  margin: 0 0 20px;
}
fieldset {
  border: 0;
  padding: 0;
  margin: 0;
  min-width: 0;
}
label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 16px;
}
input {
  display: block;
  box-sizing: border-box;
  border: 1px solid #dbd3cd;
  border-radius: 8px;
  padding: 0 14px;
  height: 46px;
  width: 100%;
  min-width: 0;
  font-size: 16px;
  color: inherit;
}
label > input,
.secret {
  margin-top: 8px;
}
.secret {
  position: relative;
}
.secret input {
  padding-right: 46px;
}
.secret button {
  position: absolute;
  right: 12px;
  color: #725c50;
}
button:not(.el-button) {
  border: none;
  background: none;
  color: #a53e00;
  cursor: pointer;
  padding: 6px 0;
  white-space: nowrap;
  font-size: 14px;
}
button:disabled {
  opacity: 0.58;
}
.links {
  justify-content: space-between;
  margin-top: 12px;
}
.login-actions button {
  width: 100%;
  height: 46px;
  font-weight: bold;
}
p[role='alert'] {
  color: #ad2419;
}
small {
  display: block;
  margin: 6px 0 16px;
}
@media (max-width: 800px) {
  .wrap {
    display: block;
    max-width: 460px;
  }
  .poster h1,
  .poster p,
  .goods {
    display: none;
  }
  .brand {
    margin-bottom: 22px;
  }
  .account {
    padding: 24px;
  }
}
</style>
