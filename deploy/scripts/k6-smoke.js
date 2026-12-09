import http from 'k6/http'
import { check, sleep } from 'k6'

export const options = { vus: 5, duration: '30s' }

const BASE = __ENV.GATEWAY_URL || 'http://localhost:8080'

export default function () {
  const login = http.post(`${BASE}/api/auth/login`, JSON.stringify({
    username: 'buyer1',
    password: '123456'
  }), { headers: { 'Content-Type': 'application/json' } })
  check(login, { 'login ok': (r) => r.status === 200 })
  const body = login.json()
  const token = body && body.data && body.data.token
  const headers = token ? { Authorization: `Bearer ${token}` } : {}
  const products = http.get(`${BASE}/api/products?page=1&size=10`, { headers })
  check(products, { 'products ok': (r) => r.status === 200 })
  sleep(1)
}