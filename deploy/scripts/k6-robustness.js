/**
 * k6 鲁棒性：伪造鉴权、畸形参数、注入串（不应 5xx）。
 *
 *   k6 run -e GATEWAY_URL=http://HOST:8080 deploy/scripts/k6-robustness.js
 */
import http from 'k6/http'
import { check } from 'k6'

export const options = { vus: 5, duration: '25s' }

const BASE = __ENV.GATEWAY_URL || 'http://localhost:8080'
const payloads = ["' OR 1=1 --", '<script>alert(1)</script>', '../../etc/passwd', 'A'.repeat(400)]

export default function () {
  const unauth = http.get(`${BASE}/api/trade/cart`)
  check(unauth, { 'cart needs auth': (r) => r.status === 401 || r.status === 403 })

  const fake = http.get(`${BASE}/api/users/me`, {
    headers: { Authorization: 'Bearer fake.jwt.token' }
  })
  check(fake, { 'fake jwt rejected': (r) => r.status === 401 || r.status === 403 })

  const spoof = http.get(`${BASE}/api/users/me`, {
    headers: { 'X-User-Id': '1', 'X-User-Role': 'ADMIN' }
  })
  check(spoof, { 'spoof header rejected': (r) => r.status === 401 || r.status === 403 })

  const badJson = http.post(`${BASE}/api/auth/login`, '{bad', {
    headers: { 'Content-Type': 'application/json' }
  })
  check(badJson, {
    'bad json is 400': (r) => r.status === 400,
    'bad json not 5xx': (r) => r.status < 500
  })

  const badId = http.get(`${BASE}/api/products/not-a-number`)
  check(badId, {
    'non-numeric id is 400': (r) => r.status === 400,
    'non-numeric id not 5xx': (r) => r.status < 500
  })

  const p = payloads[Math.floor(Math.random() * payloads.length)]
  const search = http.get(`${BASE}/api/products?page=1&size=5&keyword=${encodeURIComponent(p)}`)
  check(search, { 'search payload not 5xx': (r) => r.status < 500 })

  const huge = http.get(`${BASE}/api/products?page=-1&size=99999`)
  check(huge, { 'huge page not 5xx': (r) => r.status < 500 })
}
