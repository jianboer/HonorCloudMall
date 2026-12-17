const { request } = require('../../utils/request')

Page({
  data: { wallet: null },
  onShow() {
    if (!wx.getStorageSync('token')) {
      wx.navigateTo({ url: '/pages/login/login' })
      return
    }
    request('/users/wallet', 'GET')
      .then((wallet) => this.setData({ wallet }))
      .catch((e) => wx.showToast({ title: String(e), icon: 'none' }))
  },
  recharge() {
    request('/users/wallet/recharge', 'POST', { amount: 100 })
      .then(() => {
        wx.showToast({ title: '充值成功' })
        this.onShow()
      })
      .catch((e) => wx.showToast({ title: String(e), icon: 'none' }))
  }
})