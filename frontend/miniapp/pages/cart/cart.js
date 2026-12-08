const { request, newIdempotentKey } = require('../../utils/request')

Page({
  data: { lines: [], pointsToUse: 0 },
  onShow() {
    if (!wx.getStorageSync('token')) {
      wx.navigateTo({ url: '/pages/login/login' })
      return
    }
    request('/trade/cart/details', 'GET')
      .then((lines) => this.setData({ lines: lines || [] }))
      .catch(() => {})
  },
  onPointsInput(e) {
    this.setData({ pointsToUse: Number(e.detail.value) || 0 })
  },
  async checkout() {
    try {
      const invalid = (this.data.lines || []).find((l) => l.valid === false)
      if (invalid) {
        wx.showToast({ title: invalid.invalidReason || '购物车有失效商品', icon: 'none' })
        return
      }
      const body = { pointsToUse: this.data.pointsToUse || null }
      const idem = newIdempotentKey()
      const order = await request('/trade/orders', 'POST', body, { 'X-Idempotent-Key': idem })
      wx.navigateTo({ url: '/pages/order/order?id=' + order.order.id })
    } catch (e) {
      wx.showToast({ title: String(e), icon: 'none' })
    }
  }
})