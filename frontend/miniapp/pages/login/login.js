const { request } = require('../../utils/request')

Page({
  data: { username: 'buyer1', password: '123456' },
  onUser(e) { this.setData({ username: e.detail.value }) },
  onPass(e) { this.setData({ password: e.detail.value }) },
  async login() {
    try {
      const data = await request('/auth/login', 'POST', this.data)
      wx.setStorageSync('token', data.token)
      if (data.refreshToken) wx.setStorageSync('refresh_token', data.refreshToken)
      wx.showToast({ title: '登录成功' })
      wx.navigateBack()
    } catch (e) {
      wx.showToast({ title: String(e), icon: 'none' })
    }
  }
})