const KEY = 'hc_compare'
const MAX = 4

export function getCompareIds() {
  try {
    const raw = JSON.parse(localStorage.getItem(KEY) || '[]')
    return Array.isArray(raw) ? raw.map(Number).filter((n) => n > 0) : []
  } catch {
    return []
  }
}

function save(ids) {
  localStorage.setItem(KEY, JSON.stringify(ids.slice(0, MAX)))
}

export function isInCompare(productId) {
  return getCompareIds().includes(Number(productId))
}

/** @returns {'added'|'removed'|'full'} */
export function toggleCompare(productId) {
  const id = Number(productId)
  const ids = getCompareIds()
  const idx = ids.indexOf(id)
  if (idx >= 0) {
    ids.splice(idx, 1)
    save(ids)
    return 'removed'
  }
  if (ids.length >= MAX) {
    return 'full'
  }
  ids.push(id)
  save(ids)
  return 'added'
}

export function removeCompare(productId) {
  const id = Number(productId)
  save(getCompareIds().filter((x) => x !== id))
}

export function clearCompare() {
  localStorage.removeItem(KEY)
}