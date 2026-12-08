function newIdempotentKey() {
  return Date.now().toString(36) + Math.random().toString(36).slice(2, 12)
}

function request(path, method, data, extraHeaders) {
  const token = wx.getStorageSync('token')
  const headers = { ...(extraHeaders || {}) }
  if (token) headers.Authorization = 'Bearer ' + token
  return new Promise((resolve, reject) => {
    wx.request({
      url: getApp().globalData.baseUrl + path,
      method,
      data,
      header: headers,
      success(res) {
        const body = res.data
        if (body && body.code === 0) resolve(body.data)
        else reject(body?.message || '请求失败')
      },
      fail: reject
    })
  })
}

module.exports = { request, newIdempotentKey }