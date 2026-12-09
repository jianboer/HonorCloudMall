function newIdempotentKey() {
  return Date.now().toString(36) + Math.random().toString(36).slice(2, 12)
}

let refreshPromise = null

function refreshToken() {
  if (refreshPromise) return refreshPromise
  refreshPromise = new Promise((resolve, reject) => {
    const rt = wx.getStorageSync('refresh_token')
    if (!rt) {
      refreshPromise = null
      reject(new Error('未登录'))
      return
    }
    wx.request({
      url: getApp().globalData.baseUrl + '/auth/refresh',
      method: 'POST',
      data: { refreshToken: rt },
      header: { 'Content-Type': 'application/json;charset=utf-8' },
      success(res) {
        const body = res.data
        if (body && body.code === 0 && body.data && body.data.token) {
          wx.setStorageSync('token', body.data.token)
          if (body.data.refreshToken) wx.setStorageSync('refresh_token', body.data.refreshToken)
          resolve(body.data.token)
        } else {
          reject(body?.message || '刷新失败')
        }
      },
      fail: reject,
      complete() {
        refreshPromise = null
      }
    })
  })
  return refreshPromise
}

function request(path, method, data, extraHeaders, retried) {
  const token = wx.getStorageSync('token')
  const headers = { 'Content-Type': 'application/json;charset=utf-8', Accept: 'application/json;charset=utf-8', ...(extraHeaders || {}) }
  if (token) headers.Authorization = 'Bearer ' + token
  return new Promise((resolve, reject) => {
    wx.request({
      url: getApp().globalData.baseUrl + path,
      method,
      data,
      header: headers,
      success(res) {
        const body = res.data
        if (res.statusCode === 401 && !retried && wx.getStorageSync('refresh_token')) {
          refreshToken()
            .then(() => request(path, method, data, extraHeaders, true).then(resolve).catch(reject))
            .catch(reject)
          return
        }
        if (body && body.code === 0) resolve(body.data)
        else reject(body?.message || '请求失败')
      },
      fail: reject
    })
  })
}

module.exports = { request, newIdempotentKey }