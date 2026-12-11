import { createA11yNow, wasExited, fullPreset } from 'a11y-now'
import { fixedCrosshair } from './a11y-crosshair'
import { createRobustWebSpeechEngine, fixedSpeech } from './a11y-speech'

/**
 * 无障碍工具栏（a11y-now）
 * - 默认不打扰：点击「无障碍」悬浮按钮再展开
 * - 十字线：修复重置后叠线
 * - 阅读方式：适配商城 DOM + 强化中文 TTS，避免连读静默失败
 */
let instance = null

function pluginName(input) {
  return input?.plugin?.name || input?.name || ''
}

function buildOptions() {
  const preset = fullPreset()
  const plugins = preset.plugins.map((p) => {
    const name = pluginName(p)
    if (name === 'crosshair') return fixedCrosshair()
    if (name === 'speech') return fixedSpeech()
    return p
  })
  return {
    enabled: false,
    locale: 'zh-CN',
    colorScheme: 'auto',
    speechEngine: createRobustWebSpeechEngine(),
    plugins,
    themes: preset.themes
  }
}

export function initA11y() {
  if (instance || typeof window === 'undefined') return instance
  void wasExited()
  // 预热浏览器中文音色列表
  try {
    window.speechSynthesis?.getVoices()
  } catch {
    /* ignore */
  }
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
