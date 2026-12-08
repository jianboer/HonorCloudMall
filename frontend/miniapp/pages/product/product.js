const { request } = require('../../utils/request')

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
  }
})