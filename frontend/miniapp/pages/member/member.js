const { request, newIdempotentKey } = require('../../utils/request')

Page({
  data: { points: null, plans: [], upgrading: false },
  onShow() {
    if (!wx.getStorageSync('token')) {
      wx.navigateTo({ url: '/pages/login/login' })
      return
    }
    Promise.all([
      request('/users/points', 'GET'),
      request('/users/points/tier-plans', 'GET')
    ])
      .then(([points, plans]) => this.setData({ points, plans }))
      .catch((err) => wx.showToast({ title: String(err), icon: 'none' }))
  },
  upgrade(e) {
    if (this.data.upgrading || this.data.points?.tierLocked === 1) {
      wx.showToast({ title: '无需重复购买', icon: 'none' })
      return
    }
    const { tier, pay } = e.currentTarget.dataset
    const plan = (this.data.plans || []).find((p) => p.tier === tier)
    if (!plan) return
    if (pay === 'POINTS' && (this.data.points?.balance ?? 0) < plan.pointsCost) {
      wx.showToast({ title: '积分不足', icon: 'none' })
      return
    }
    this.setData({ upgrading: true })
    request(
      '/users/points/upgrade-tier',
      'POST',
      { tier, payType: pay },
      { 'X-Idempotent-Key': newIdempotentKey() }
    )
      .then((points) => {
        wx.showToast({ title: '升级成功' })
        this.setData({ points })
      })
      .catch((err) => wx.showToast({ title: String(err), icon: 'none' }))
      .finally(() => this.setData({ upgrading: false }))
  }
})