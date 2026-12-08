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
    request(`/trade/orders/${id}/pay`, 'POST').then(() => {
      wx.showToast({ title: '支付成功' })
      this.onShow()
    })
  }
})