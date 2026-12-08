const { request } = require('../../utils/request')

Page({
  data: { orders: [] },
  onShow() {
    request('/trade/orders', 'GET').then((list) => {
      this.setData({ orders: list || [] })
    }).catch((e) => wx.showToast({ title: String(e), icon: 'none' }))
  },
  pay(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/order/order?id=${id}` })
  },
  logistics(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/logistics/logistics?id=${id}` })
  }
})