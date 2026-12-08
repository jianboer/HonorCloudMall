const { request, newIdempotentKey } = require('../../utils/request')

Page({
  data: { product: null, skus: [] },
  onLoad(query) {
    const id = query.id
    request(`/products/${id}`, 'GET').then((detail) => {
      this.setData({ product: detail, skus: detail.skus || [] })
    }).catch((e) => wx.showToast({ title: String(e), icon: 'none' }))
  },
  addCart(e) {
    const skuId = e.currentTarget.dataset.skuid
    request('/trade/cart', 'POST', { skuId, quantity: 1 }).then(() => {
      wx.showToast({ title: '已加购' })
    }).catch((err) => wx.showToast({ title: String(err), icon: 'none' }))
  },
  buyNow(e) {
  if (!wx.getStorageSync('token')) {
      wx.navigateTo({ url: '/pages/login/login' })
      return
    }
    const skuId = e.currentTarget.dataset.skuid
    const idem = newIdempotentKey()
    request('/trade/orders/direct', 'POST', { skuId, quantity: 1 }, { 'X-Idempotent-Key': idem })
      .then((order) => wx.navigateTo({ url: '/pages/order/order?id=' + order.order.id }))
      .catch((err) => wx.showToast({ title: String(err), icon: 'none' }))
  }
})