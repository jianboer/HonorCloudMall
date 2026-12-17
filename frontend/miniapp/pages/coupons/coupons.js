const { request } = require('../../utils/request')

Page({
  data: { coupons: [] },
  onShow() {
    request('/promotions/coupons', 'GET').then((list) => this.setData({ coupons: list || [] }))
      .catch(() => wx.showToast({ title: '请先登录领券', icon: 'none' }))
  },
  claim(e) {
    const code = e.currentTarget.dataset.code
    request(`/promotions/coupons/${code}/claim`, 'POST', {}, { 'X-Idempotent-Key': Date.now().toString() })
      .then(() => wx.showToast({ title: '已领取' }))
  }
})