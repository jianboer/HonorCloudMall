const { request } = require('../../utils/request')

Page({
  data: { items: [] },
  onShow() {
    if (!wx.getStorageSync('token')) {
      wx.navigateTo({ url: '/pages/login/login' })
      return
    }
    request('/trade/cart', 'GET').then((items) => this.setData({ items })).catch(() => {})
  },
  async checkout() {
    try {
      const order = await request('/trade/orders', 'POST', {})
      await request('/trade/orders/' + order.order.id + '/pay', 'POST')
      wx.showToast({ title: '支付成功' })
    } catch (e) {
      wx.showToast({ title: String(e), icon: 'none' })
    }
  }
})