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
  localStorage.removeItem('userId')
  localStorage.removeItem('username')
  localStorage.removeItem('role')
}

export function saveAuthSession(data) {
  if (!data?.token) return
  localStorage.setItem('token', data.token)
  if (data.refreshToken) localStorage.setItem('refresh_token', data.refreshToken)
  if (data.userId != null) localStorage.setItem('userId', String(data.userId))
  if (data.username) localStorage.setItem('username', data.username)
  if (data.role) localStorage.setItem('role', data.role)
}

function parseResponseBody(data) {
  if (data == null) return null
  if (typeof data === 'string') {
    try {
      return JSON.parse(data)
    } catch {
      return { message: data }
    }
  }
  return data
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
  saveAuthSession(body.data)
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

function isAuthFailure(status, body, message) {
  if (status === 401 || body?.code === 401) return true
  const msg = `${body?.message || ''} ${message || ''}`
  return /未登录|登录已过期|令牌无效|缺少请求头\s*X-User-Id|请先登录/i.test(msg)
}

function authErrorMessage(status, body, fallback) {
  if (body?.message) {
    if (/缺少请求头\s*X-User-Id/i.test(body.message)) {
      return '登录状态无效，请重新登录后再试'
    }
    return body.message
  }
  if (status === 401) return '未登录或登录已过期，请重新登录'
  if (status === 403) return '没有权限执行该操作'
  if (status === 504 || status === 408) return '请求超时，请缩短指令后重试'
  return fallback || '请求失败'
}

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  config.headers = config.headers || {}
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (res) => {
    const body = parseResponseBody(res.data)
    if (body && typeof body.code === 'number' && body.code !== 0) {
      if (isAuthFailure(res.status, body, body.message)) {
        clearAuth()
      }
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body?.data
  },
  async (err) => {
    const original = err.config
    const status = err.response?.status
    const body = parseResponseBody(err.response?.data)
    const authFail = isAuthFailure(status, body, err.message)
    if (authFail && original && !original._retried && localStorage.getItem('refresh_token')) {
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
    if (authFail) {
      clearAuth()
    }
    const msg = authErrorMessage(status, body, err.message)
    return Promise.reject(new Error(msg))
  }
)

export default http
