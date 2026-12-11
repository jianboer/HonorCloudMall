import { createA11yNow, wasExited } from 'a11y-now'

/**
 * 无障碍工具栏（a11y-now）
 * - 默认不打扰：点击「无障碍」悬浮按钮再展开
 * - 尊重用户上次「退出服务」选择
 */
let instance = null

export function initA11y() {
  if (instance || typeof window === 'undefined') return instance
  if (wasExited()) {
    // 仍创建实例，便于触发按钮复活工具栏
  }
  instance = createA11yNow({
    enabled: false,
    locale: 'zh-CN',
    colorScheme: 'auto'
  })
  instance.mount()
  return instance
}

export function toggleA11y() {
  if (!instance) initA11y()
  return instance?.toggleEnabled()
}

export function getA11y() {
  return instance
}
