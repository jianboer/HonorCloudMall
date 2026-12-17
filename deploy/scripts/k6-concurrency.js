/**
 * k6 并发浏览 + 登录（可选）。
 *
 *   k6 run -e GATEWAY_URL=http://HOST:8080 deploy/scripts/k6-concurrency.js
 *   k6 run -e GATEWAY_URL=http://HOST:8080 -e VUS=40 -e DURATION=45s deploy/scripts/k6-concurrency.js
 */
import http from 'k6/http'
import { check, sleep } from 'k6'
import { Rate } from 'k6/metrics'

const failRate = new Rate('biz_fail')

export const options = {
  vus: Number(__ENV.VUS || 20),
  duration: __ENV.DURATION || '40s',
  thresholds: {
    http_req_failed: ['rate<0.15'],
    biz_fail: ['rate<0.1']
  }
}

const BASE = __ENV.GATEWAY_URL || 'http://localhost:8080'

export default function () {
  const login = http.post(
    `${BASE}/api/auth/login`,
    JSON.stringify({ username: 'buyer1', password: '123456' }),
    { headers: { 'Content-Type': 'application/json' } }
  )
  const loginOk = check(login, { 'login 200/429': (r) => r.status === 200 || r.status === 429 })
  failRate.add(!loginOk && login.status !== 429)

  const token = login.status === 200 ? login.json()?.data?.token : null
  const headers = token ? { Authorization: `Bearer ${token}` } : {}

  const products = http.get(`${BASE}/api/products?page=1&size=10`, { headers })
  const productsOk = check(products, {
    'products 200/429': (r) => r.status === 200 || r.status === 429
  })
  failRate.add(!productsOk)

  const home = http.get(`${BASE}/api/home/content`)
  check(home, { 'home 200/429': (r) => r.status === 200 || r.status === 429 })

  if (token) {
    const cart = http.get(`${BASE}/api/trade/cart/details`, { headers })
    check(cart, { 'cart 200/401/429': (r) => [200, 401, 429].includes(r.status) })
  }
  sleep(0.3)
}
