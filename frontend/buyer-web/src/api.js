import axios from 'axios'

const http = axios.create({ baseURL: '/api' })

export function newIdempotentKey() {
  return crypto.randomUUID()
}

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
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
  (err) => Promise.reject(err)
)

export default http