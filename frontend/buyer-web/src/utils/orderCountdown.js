/** @param {string|Date} expireAt */
export function formatCountdown(expireAt) {
  if (!expireAt) return ''
  const end = new Date(expireAt).getTime()
  const diff = end - Date.now()
  if (diff <= 0) return '已超时'
  const m = Math.floor(diff / 60000)
  const s = Math.floor((diff % 60000) / 1000)
  return `${m}分${String(s).padStart(2, '0')}秒`
}

export function isExpired(expireAt) {
  if (!expireAt) return false
  return new Date(expireAt).getTime() <= Date.now()
}