const { request } = require('../../utils/request')

Page({
  data: { products: [] },
  onShow() {
    request('/products?page=1&size=20', 'GET')
      .then((page) => this.setData({ products: page.records || [] }))
      .catch((e) => wx.showToast({ title: String(e), icon: 'none' }))
  },
  openDetail(e) {
    wx.navigateTo({ url: '/pages/product/product?id=' + e.currentTarget.dataset.id })
  }
})