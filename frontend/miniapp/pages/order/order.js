const { request, newIdempotentKey } = require('../../utils/request')

Page({
  data: { detail: null, payChannel: 'MOCK' },
  onLoad(query) {
    this.orderId = query.id
    request(`/trade/orders/${query.id}`, 'GET')
      .then((detail) => this.setData({ detail }))
      .catch((e) => wx.showToast({ title: String(e), icon: 'none' }))
  },
  onChannel(e) {
    this.setData({ payChannel: e.detail.value })
  },
  pay() {
    const ch = this.data.payChannel
    request(`/trade/orders/${this.orderId}/pay?payChannel=${ch}`, 'POST', {}, { 'X-Idempotent-Key': newIdempotentKey() })
      .then(() => {
        wx.showToast({ title: '支付成功' })
        wx.navigateBack()
      })
      .catch((e) => wx.showToast({ title: String(e), icon: 'none' }))
  }
})