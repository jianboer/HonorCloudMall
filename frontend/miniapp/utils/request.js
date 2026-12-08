function request(path, method, data) {
  const token = wx.getStorageSync('token')
  return new Promise((resolve, reject) => {
    wx.request({
      url: getApp().globalData.baseUrl + path,
      method,
      data,
      header: token ? { Authorization: 'Bearer ' + token } : {},
      success(res) {
        const body = res.data
        if (body && body.code === 0) resolve(body.data)
        else reject(body?.message || '请求失败')
      },
      fail: reject
    })
  })
}

module.exports = { request }