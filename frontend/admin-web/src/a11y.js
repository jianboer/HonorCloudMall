import { createA11yNow, wasExited, fullPreset } from 'a11y-now'
import { fixedCrosshair } from './a11y-crosshair'

/**
 * 无障碍工具栏（a11y-now）
 * - 默认不打扰：点击「无障碍」悬浮按钮再展开
 * - 十字线使用修复版，避免「十字线 → 重置 → 再开」叠线
 */
let instance = null

function pluginName(input) {
  return input?.plugin?.name || input?.name || ''
}

function buildOptions() {
  const preset = fullPreset()
  let replaced = false
  const plugins = preset.plugins.map((p) => {
    if (pluginName(p) === 'crosshair') {
      replaced = true
      return fixedCrosshair()
    }
    return p
  })
  if (!replaced) plugins.push(fixedCrosshair())
  return {
    enabled: false,
    locale: 'zh-CN',
    colorScheme: 'auto',
    plugins,
    themes: preset.themes
  }
}

export function initA11y() {
  if (instance || typeof window === 'undefined') return instance
  void wasExited()
  instance = createA11yNow(buildOptions())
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
