const { request } = require('../../utils/request')

Page({
  data: { profile: null, points: null },
  onShow() {
    Promise.all([
      request('/users/me', 'GET'),
      request('/users/points', 'GET')
    ]).then(([profile, points]) => {
      this.setData({ profile, points })
    }).catch(() => wx.navigateTo({ url: '/pages/login/login' }))
  }
})