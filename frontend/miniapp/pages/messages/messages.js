const { request } = require('../../utils/request')

Page({
  data: { list: [] },
  onShow() {
    request('/users/notifications', 'GET')
      .then((list) => this.setData({ list: list || [] }))
      .catch((e) => wx.showToast({ title: String(e), icon: 'none' }))
  },
  read(e) {
    const id = e.currentTarget.dataset.id
    request('/users/notifications/' + id + '/read', 'POST').then(() => this.onShow())
  }
})