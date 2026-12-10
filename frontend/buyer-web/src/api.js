import axios from 'axios'

const http = axios.create({
  baseURL: '/api',
  timeout: 60000,
  headers: {
    Accept: 'application/json;charset=utf-8',
    'Content-Type': 'application/json;charset=utf-8'
  }
})

let refreshPromise = null

export function newIdempotentKey() {
  return crypto.randomUUID()
}

export function clearAuth() {
  localStorage.removeItem('token')
  localStorage.removeItem('refresh_token')
}

async function refreshAccessToken() {
  const refreshToken = localStorage.getItem('refresh_token')
  if (!refreshToken) {
    throw new Error('未登录或会话已过期，请重新登录')
  }
  const res = await axios.post('/api/auth/refresh', { refreshToken })
  const body = res.data
  if (!body || body.code !== 0 || !body.data?.token) {
    throw new Error(body?.message || '刷新登录失败，请重新登录')
  }
  localStorage.setItem('token', body.data.token)
  if (body.data.refreshToken) {
    localStorage.setItem('refresh_token', body.data.refreshToken)
  }
  return body.data.token
}

function doRefresh() {
  if (!refreshPromise) {
    refreshPromise = refreshAccessToken().finally(() => {
      refreshPromise = null
    })
  }
  return refreshPromise
}

function authErrorMessage(status, body, fallback) {
  if (body?.message) return body.message
  if (status === 401) return '未登录或登录已过期，请重新登录'
  if (status === 403) return '没有权限执行该操作'
  if (status === 504 || status === 408) return '请求超时，请缩短指令后重试'
  return fallback || '请求失败'
}

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers = config.headers || {}
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (res) => {
    const body = res.data
    if (body && typeof body.code === 'number' && body.code !== 0) {
      if (body.code === 401) {
        clearAuth()
      }
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body?.data
  },
  async (err) => {
    const original = err.config
    const status = err.response?.status
    const body = err.response?.data
    const expired = status === 401 || (body && body.code === 401)
    if (expired && original && !original._retried && localStorage.getItem('refresh_token')) {
      original._retried = true
      try {
        const token = await doRefresh()
        original.headers = original.headers || {}
        original.headers.Authorization = `Bearer ${token}`
        return http.request(original)
      } catch (refreshErr) {
        clearAuth()
        return Promise.reject(new Error(refreshErr?.message || '登录已过期，请重新登录'))
      }
    }
    if (expired) {
      clearAuth()
    }
    const msg = authErrorMessage(status, body, err.message)
    return Promise.reject(new Error(msg))
  }
)

export default http
