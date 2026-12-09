const { request, newIdempotentKey } = require('../../utils/request')

Page({
  data: { list: [] },
  onShow() {
    this.load()
  },
  async load() {
    try {
      const list = await request('/promotions/seckill/ongoing', 'GET')
      this.setData({ list: list || [] })
    } catch (e) {
      wx.showToast({ title: e.message || '加载失败', icon: 'none' })
    }
  },
  async claim(e) {
    const id = e.currentTarget.dataset.id
    const token = wx.getStorageSync('token')
    if (!token) {
      wx.navigateTo({ url: '/pages/login/login' })
      return
    }
    try {
      await request(`/promotions/seckill/${id}/claim`, 'POST', null, {
        'X-Idempotent-Key': newIdempotentKey()
      })
      const detail = await request('/trade/orders/seckill', 'POST', { seckillActivityId: id }, {
        'X-Idempotent-Key': newIdempotentKey()
      })
      const orderId = detail.order && detail.order.id
      wx.showToast({ title: '订单已创建' })
      if (orderId) wx.navigateTo({ url: `/pages/order/order?id=${orderId}` })
    } catch (err) {
      wx.showToast({ title: err.message || '失败', icon: 'none' })
    }
  }
})