const { request } = require('../../utils/request')

Page({
  data: { rows: [], orderId: '', title: '', taxNo: '' },
  onShow() {
    request('/trade/invoices', 'GET').then((rows) => this.setData({ rows: rows || [] }))
      .catch(() => wx.navigateTo({ url: '/pages/login/login' }))
  },
  onOrderId(e) { this.setData({ orderId: e.detail.value }) },
  onTitle(e) { this.setData({ title: e.detail.value }) },
  onTaxNo(e) { this.setData({ taxNo: e.detail.value }) },
  apply() {
    const orderId = Number(this.data.orderId)
    if (!orderId || !this.data.title) {
      wx.showToast({ title: '请填写订单ID和抬头', icon: 'none' })
      return
    }
    request('/trade/invoices', 'POST', {
      orderId,
      title: this.data.title,
      taxNo: this.data.taxNo || undefined
    }).then(() => {
      wx.showToast({ title: '已提交' })
      this.onShow()
    })
  }
})