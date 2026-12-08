const { request } = require('../../utils/request')

Page({
  data: { points: null, plans: [] },
  onShow() {
    if (!wx.getStorageSync('token')) {
      wx.navigateTo({ url: '/pages/login/login' })
      return
    }
    Promise.all([
      request('/users/points', 'GET'),
      request('/users/points/tier-plans', 'GET')
    ]).then(([points, plans]) => this.setData({ points, plans }))
  },
  upgrade(e) {
    const { tier, pay } = e.currentTarget.dataset
    request('/users/points/upgrade-tier', 'POST', { tier, payType: pay })
      .then((points) => {
        wx.showToast({ title: '升级成功' })
        this.setData({ points })
      })
      .catch((err) => wx.showToast({ title: String(err), icon: 'none' }))
  }
})