const { request } = require('../../utils/request')

Page({
  data: { rows: [] },
  onShow() {
    if (!wx.getStorageSync('token')) {
      wx.navigateTo({ url: '/pages/login/login' })
      return
    }
    request('/aftersale/requests', 'GET')
      .then((rows) => this.setData({ rows: rows || [] }))
      .catch((e) => wx.showToast({ title: String(e), icon: 'none' }))
  }
})