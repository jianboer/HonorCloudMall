import { createA11yNow, wasExited } from 'a11y-now'

let instance = null

export function initA11y() {
  if (instance || typeof window === 'undefined') return instance
  void wasExited()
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
