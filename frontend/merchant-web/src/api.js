import axios from 'axios'

const http = axios.create({
  baseURL: '/api',
  headers: {
    Accept: 'application/json;charset=utf-8',
    'Content-Type': 'application/json;charset=utf-8'
  }
})

export function newIdempotentKey() {
  return crypto.randomUUID()
}

const SHOP_KEY = 'merchant_shop_id'

export function getMerchantShopId() {
  const raw = localStorage.getItem(SHOP_KEY)
  if (!raw) return null
  const n = Number(raw)
  return Number.isFinite(n) ? n : null
}

export function setMerchantShopId(id) {
  if (id == null) localStorage.removeItem(SHOP_KEY)
  else localStorage.setItem(SHOP_KEY, String(id))
}

/** 多店铺商家接口统一带上 shopId */
export function merchantShopParams(extra = {}) {
  const shopId = getMerchantShopId()
  return shopId ? { ...extra, shopId } : extra
}
const TOKEN_KEY = 'merchant_token'
const REFRESH_KEY = 'merchant_refresh_token'

let refreshPromise = null

async function refreshAccessToken() {
  const refreshToken = localStorage.getItem(REFRESH_KEY)
  if (!refreshToken) throw new Error('未登录或会话已过期')
  const res = await axios.post('/api/auth/refresh', { refreshToken })
  const body = res.data
  if (!body || body.code !== 0 || !body.data?.token) {
    throw new Error(body?.message || '刷新登录失败')
  }
  localStorage.setItem(TOKEN_KEY, body.data.token)
  if (body.data.refreshToken) localStorage.setItem(REFRESH_KEY, body.data.refreshToken)
  return body.data.token
}

function doRefresh() {
  if (!refreshPromise) {
    refreshPromise = refreshAccessToken().finally(() => { refreshPromise = null })
  }
  return refreshPromise
}

http.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

http.interceptors.response.use(
  (res) => {
    const body = res.data
    if (body && typeof body.code === 'number' && body.code !== 0) {
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body?.data
  },
  async (err) => {
    const original = err.config
    const status = err.response?.status
    const body = err.response?.data
    const expired = status === 401 || (body && body.code === 401)
    if (expired && original && !original._retried && localStorage.getItem(REFRESH_KEY)) {
      original._retried = true
      try {
        const token = await doRefresh()
        original.headers.Authorization = `Bearer ${token}`
        return http.request(original)
      } catch {
        localStorage.removeItem(TOKEN_KEY)
        localStorage.removeItem(REFRESH_KEY)
      }
    }
    return Promise.reject(new Error(body?.message || err.message || '请求失败'))
  }
)

export default http