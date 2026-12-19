import { computed, ref } from 'vue'
import http from '../api'

export const money = (n) => '¥' + Number(n || 0).toFixed(2)
export const lineAmount = (row) =>
  (Math.round(Number(row.price || 0) * 100) * row.quantity) / 100
export const selectionKey = () =>
  'cart-selection:' + localStorage.getItem('userId')
export function groupRows(rows) {
  const groups = new Map()
  for (const row of rows) {
    const key = row.valid ? row.shopId || 'unknown' : 'invalid'
    if (!groups.has(key))
      groups.set(key, {
        key,
        name: row.valid ? row.shopName || '其他商品' : '失效商品',
        rows: [],
      })
    groups.get(key).rows.push(row)
  }
  return [...groups.values()]
}

export function useCartLines() {
  const rows = ref([])
  const groups = computed(() => groupRows(rows.value))
  const cache = new Map()
  function get(path) {
    if (!cache.has(path))
      cache.set(
        path,
        http.get(path).catch(() => {
          cache.delete(path)
          return null
        }),
      )
    return cache.get(path)
  }
  async function loadLines(ids) {
    const lines = await http.get('/trade/cart/details')
    const selected = ids ? lines.filter((l) => ids.includes(l.skuId)) : lines
    rows.value = await Promise.all(
      selected.map(async (row) => {
        if (!row.valid) return row
        const sku = await get('/products/skus/' + row.skuId)
        const product =
          sku?.productId && (await get('/products/' + sku.productId))
        const shop =
          product?.shopId && (await get('/products/shops/' + product.shopId))
        return {
          ...row,
          productId: sku?.productId,
          coverUrl: product?.coverUrl,
          shopId: product?.shopId,
          shopName: shop?.name,
        }
      }),
    )
  }
  return { rows, groups, loadLines }
}
