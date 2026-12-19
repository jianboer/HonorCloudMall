import http from '../api'
export async function loadOffers(type) {
  const rows = await http.get('/promotions/' + type + '/ongoing')
  const products = new Map()
  return Promise.all(
    rows.map(async (row) => {
      const sku = await http
        .get('/products/skus/' + row.skuId)
        .catch(() => null)
      const productId = row.productId ?? sku?.productId
      if (productId && !products.has(productId))
        products.set(
          productId,
          http.get('/products/' + productId).catch(() => null),
        )
      const product = await products.get(productId)
      const left =
        row.stockLeft ??
        (row.stockLimit != null
          ? Math.max(0, row.stockLimit - (row.soldCount || 0))
          : null)
      return {
        ...row,
        productId,
        left,
        productName: product?.name || row.title || row.promotionTitle,
        coverUrl: product?.coverUrl,
        skuName: sku?.skuName,
      }
    }),
  )
}
