const { request } = require('../../utils/request')

Page({
  data: { trace: null },
  onLoad(query) {
    request(`/trade/orders/${query.id}/logistics`, 'GET')
      .then((trace) => this.setData({ trace }))
      .catch((e) => wx.showToast({ title: String(e), icon: 'none' }))
  }
})