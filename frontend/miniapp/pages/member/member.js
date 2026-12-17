const { request, newIdempotentKey } = require('../../utils/request')

const tierRank = { NORMAL: 0, SILVER: 1, GOLD: 2 }

Page({
  data: { points: null, plans: [], upgrading: false },
  onShow() {
    if (!wx.getStorageSync('token')) {
      wx.navigateTo({ url: '/pages/login/login' })
      return
    }
    Promise.all([
      request('/users/points', 'GET'),
      request('/users/points/tier-plans', 'GET')
    ])
      .then(([points, plans]) => this.setData({ points, plans }))
      .catch((err) => wx.showToast({ title: String(err), icon: 'none' }))
  },
  planDisabled(tier) {
    const currentRank = tierRank[this.data.points?.tier] ?? 0
    return currentRank >= (tierRank[tier] ?? 0)
  },
  quote(plan) {
    const p = this.data.points
    const silver = (this.data.plans || []).find((x) => x.tier === 'SILVER')
    if (p?.tierLocked === 1 && p?.tier === 'SILVER' && plan.tier === 'GOLD' && silver) {
      return {
        pointsCost: Math.max(0, plan.pointsCost - silver.pointsCost),
        walletCost: Math.max(0, Number(plan.walletCost) - Number(silver.walletCost))
      }
    }
    return { pointsCost: plan.pointsCost, walletCost: plan.walletCost }
  },
  upgrade(e) {
    if (this.data.upgrading) return
    const { tier, pay } = e.currentTarget.dataset
    if (this.planDisabled(tier)) {
      wx.showToast({ title: '当前等级已不低于该套餐', icon: 'none' })
      return
    }
    const plan = (this.data.plans || []).find((p) => p.tier === tier)
    if (!plan) return
    const cost = this.quote(plan)
    if (pay === 'POINTS' && (this.data.points?.balance ?? 0) < cost.pointsCost) {
      wx.showToast({ title: '积分不足', icon: 'none' })
      return
    }
    this.setData({ upgrading: true })
    request(
      '/users/points/upgrade-tier',
      'POST',
      { tier, payType: pay },
      { 'X-Idempotent-Key': newIdempotentKey() }
    )
      .then((points) => {
        wx.showToast({ title: '升级成功' })
        this.setData({ points })
      })
      .catch((err) => wx.showToast({ title: String(err), icon: 'none' }))
      .finally(() => this.setData({ upgrading: false }))
  }
})