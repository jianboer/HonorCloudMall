import http from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'
export const statuses = {
  CREATED: '待付款',
  PAID: '待发货',
  SHIPPED: '待收货',
  COMPLETED: '已完成',
  REFUNDING: '退款中',
  REFUNDED: '已退款',
  CANCELLED: '已取消',
}
export const statusName = (value) => statuses[value] || value
export const dateText = (value) => value?.replace('T', ' ').slice(0, 19) || '—'
const pending = new Set()
export async function changeOrder(order, action) {
  if (pending.has(order.id)) return false
  const label =
    action === 'confirm'
      ? '确认收货'
      : order.status === 'PAID'
        ? '取消并退款'
        : '取消订单'
  pending.add(order.id)
  try {
    await ElMessageBox.confirm(
      '订单 ' + order.orderNo + '，确定要' + label + '吗？',
      label,
      { type: 'warning', confirmButtonText: label, cancelButtonText: '返回' },
    )
    await http.post('/trade/orders/' + order.id + '/' + action)
    ElMessage.success('操作成功')
    return true
  } catch (e) {
    if (e !== 'cancel' && e !== 'close')
      ElMessage.error(e.message || '操作失败')
    return false
  } finally {
    pending.delete(order.id)
  }
}
