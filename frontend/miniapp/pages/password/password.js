const { request } = require('../../utils/request')

Page({
  data: { username: '', phone: '', smsCode: '', newPassword: '' },
  onInput(e) {
    this.setData({ [e.currentTarget.dataset.f]: e.detail.value })
  },
  sendSms() {
    request('/auth/sms/send', 'POST', { phone: this.data.phone }).then((r) => {
      wx.showModal({ title: '演示验证码', content: r.mockCode || '888888', showCancel: false })
    })
  },
  submit() {
    request('/auth/reset-password', 'POST', {
      username: this.data.username,
      phone: this.data.phone,
      smsCode: this.data.smsCode,
      newPassword: this.data.newPassword
    }).then(() => wx.showToast({ title: '已修改' }))
  }
})