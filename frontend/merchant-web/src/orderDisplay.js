const labels = {
  PAID: '待发货',
  WAIT_SHIP: '待发货',
  SHIPPED: '已发货',
  COMPLETED: '已完成',
  CREATED: '待付款',
  CANCELLED: '已取消',
  CANCELED: '已取消',
  REFUNDING: '退款中',
  REFUNDED: '已退款',
  CLOSED: '已关闭',
}
export const labelOf = (status) => labels[status] || status || '未知'
export const money = (value) =>
  value == null ? '—' : '¥' + Number(value).toFixed(2)
export const time = (value) => value?.replace('T', ' ').slice(0, 19) || '—'
