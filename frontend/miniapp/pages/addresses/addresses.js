const { request } = require('../../utils/request')

Page({
  data: { list: [], form: { receiverName: '', receiverPhone: '', detail: '', asDefault: true } },
  onShow() {
    this.load()
  },
  async load() {
    try {
      const list = await request('/users/addresses', 'GET')
      this.setData({ list: list || [] })
    } catch (e) {
      wx.showToast({ title: e.message || '加载失败', icon: 'none' })
    }
  },
  onInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [`form.${field}`]: e.detail.value })
  },
  async save() {
    const f = this.data.form
    if (!f.receiverName || !f.receiverPhone || !f.detail) {
      wx.showToast({ title: '请填写完整信息', icon: 'none' })
      return
    }
    if (!/^1[3-9]\d{9}$/.test(f.receiverPhone)) {
      wx.showToast({ title: '手机号格式不正确', icon: 'none' })
      return
    }
    try {
      await request('/users/addresses', 'POST', {
        receiverName: f.receiverName,
        receiverPhone: f.receiverPhone,
        detail: f.detail,
        province: '',
        city: '',
        district: '',
        asDefault: f.asDefault
      })
      wx.showToast({ title: '已保存' })
      this.load()
    } catch (e) {
      wx.showToast({ title: e.message || '失败', icon: 'none' })
    }
  }
})