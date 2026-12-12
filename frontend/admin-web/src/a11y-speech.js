/**
 * 强化版语音插件：适配电商 Element Plus 页面结构 + Chrome 中文 TTS 兼容。
 * 上游「阅读方式」切连读时，默认只扫 h1/p/li；商城大量文本在 div/span 上，队列为空就静默失败。
 */
import {
  configurePlugin,
  definePlugin,
  css,
  pageVar,
  speakableText
} from 'a11y-now'

/** 含 1 倍以下，方便老年/读屏用户放慢 */
export const MALL_SPEECH_RATES = [0.5, 0.75, 1, 1.25, 1.5, 2, 2.5, 3]

/** 引擎侧语速（绕开上游 speechService 最低 1 倍的 clamp） */
export const speechRateStore = { rate: 1 }

const MALL_SEGMENT_SELECTOR = [
  'h1',
  'h2',
  'h3',
  'h4',
  'h5',
  'h6',
  'p',
  'li',
  'blockquote',
  'dt',
  'dd',
  'figcaption',
  'caption',
  'th',
  'td',
  'pre',
  'summary',
  'label',
  'a',
  'button',
  '[role="button"]',
  '[role="link"]',
  '[role="heading"]',
  '.el-button',
  '.el-tag',
  '.el-menu-item',
  '.el-card__header',
  '.el-empty__description',
  '.el-form-item__label',
  '.el-table .cell',
  '.nav-a',
  '.nav-label',
  '.brand-text',
  '.page-wrap [class*="title"]',
  '.page-wrap [class*="name"]',
  '.page-wrap [class*="label"]',
  '.page-wrap [class*="desc"]',
  '.home-hero__title',
  '.home-hero__desc',
  '.home-hero__eyebrow'
].join(', ')

const HOVER_TARGET_SELECTOR =
  'a, button, [role], h1, h2, h3, h4, h5, h6, p, li, label, input, td, th, .el-button, .el-tag, .nav-a, .nav-label, [class*="title"], [class*="name"]'

const READING_ATTR = 'data-a11y-reading'
const HIGHLIGHT_STYLE = css`
  [${READING_ATTR}] {
    outline: var(${pageVar('region-outline')}, 2px solid #ff6c00) !important;
    outline-offset: 2px !important;
  }
`

const ICON_VOICE =
  '<svg viewBox="0 0 24 24"><path d="M3 9v6h4l5 5V4L7 9H3Zm13.5 3A4.5 4.5 0 0 0 14 8v8a4.5 4.5 0 0 0 2.5-4Zm-2.5-9v2a7 7 0 0 1 0 14v2a9 9 0 0 0 0-18Z"/></svg>'
const ICON_RATE =
  '<svg viewBox="0 0 24 24"><path d="M12 2a10 10 0 1 0 10 10h-2a8 8 0 1 1-8-8V2Zm1 4v6l4.5 2.7.8-1.3-3.8-2.3V6H13Z"/></svg>'
const ICON_MODE =
  '<svg viewBox="0 0 24 24"><path d="M9 2a2 2 0 0 0-2 2v8.6l-1.3-1.3a2 2 0 1 0-2.8 2.8L8.5 20H17l3-7V9a2 2 0 0 0-2-2h-1V6a2 2 0 0 0-2-2h-1a2 2 0 0 0-2-2H9Z"/></svg>'

function createHoverReading(ctx, config) {
  let timer = null
  let lastSpoken = null
  const onHover = (event) => {
    if (!config.isActive() || !ctx.speech.isEnabled()) return
    const target = event.target
    if (!target || target.closest('a11y-now-host')) return
    const el = target.closest(HOVER_TARGET_SELECTOR) ?? target
    if (el === lastSpoken) return
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => {
      lastSpoken = el
      const text = speakableText(el)
      if (text) ctx.speech.speak(text)
    }, config.delay)
  }
  document.addEventListener('mouseover', onHover, true)
  return () => {
    document.removeEventListener('mouseover', onHover, true)
    if (timer) clearTimeout(timer)
  }
}

function createContinuousReading(ctx, config) {
  let generation = 0
  let queue = []
  let index = -1
  let disposeStyle = null

  const collectSegments = (root) => {
    const segments = []
    let total = 0
    const push = (el, text) => {
      const clipped = config.limit > 0 ? text.slice(0, config.limit - total) : text
      if (!clipped || clipped.length < 2) return false
      total += clipped.length
      segments.push({ el, text: clipped })
      return config.limit <= 0 || total < config.limit
    }
    for (const el of root.querySelectorAll(config.selector)) {
      if (el.querySelector(config.selector)) continue
      if (el.closest('[hidden], [aria-hidden="true"], [data-a11y-skip], a11y-now-host')) continue
      const text = speakableText(el)
      if (text && !push(el, text)) break
    }
    if (segments.length === 0) {
      // 兜底：抓取可见大块文本节点的父元素
      const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT)
      const seen = new Set()
      while (walker.nextNode()) {
        const raw = (walker.currentNode.textContent || '').replace(/\s+/g, ' ').trim()
        if (raw.length < 4) continue
        const parent = walker.currentNode.parentElement
        if (!parent || seen.has(parent)) continue
        if (parent.closest('[hidden], [aria-hidden="true"], [data-a11y-skip], a11y-now-host, script, style')) {
          continue
        }
        seen.add(parent)
        if (!push(parent, raw)) break
        if (segments.length >= 40) break
      }
    }
    return segments
  }

  const isReading = () => index >= 0
  const clearHighlight = () => {
    document.querySelector(`[${READING_ATTR}]`)?.removeAttribute(READING_ATTR)
  }
  const highlight = (el) => {
    clearHighlight()
    el.setAttribute(READING_ATTR, 'true')
    if (config.scroll && typeof el.scrollIntoView === 'function') {
      el.scrollIntoView({ behavior: 'smooth', block: 'center' })
    }
  }
  const cleanup = () => {
    generation += 1
    queue = []
    index = -1
    clearHighlight()
    disposeStyle?.()
    disposeStyle = null
  }
  const stopReading = () => {
    if (!isReading()) return
    cleanup()
    ctx.speech.cancel()
    ctx.events.emit('speech:reading-end', {})
  }
  const speakNext = () => {
    index += 1
    const segment = queue[index]
    if (!segment) {
      cleanup()
      ctx.events.emit('speech:reading-end', {})
      config.onDone()
      return
    }
    highlight(segment.el)
    ctx.events.emit('speech:reading', { index, total: queue.length })
    const gen = generation
    ctx.speech.speak(segment.text, {
      onEnd: () => {
        if (gen === generation) speakNext()
      }
    })
  }
  const readPage = () => {
    stopReading()
    if (!ctx.speech.isEnabled() || ctx.speech.isMuted()) {
      return { ok: false, reason: 'muted' }
    }
    const root =
      document.querySelector('#main-content, main, article, [role="main"], .page-wrap') ||
      document.body
    queue = collectSegments(root)
    if (queue.length === 0) {
      return { ok: false, reason: 'empty' }
    }
    disposeStyle = ctx.dom.injectStyle('speech-reading', HIGHLIGHT_STYLE)
    speakNext()
    return { ok: true, count: queue.length }
  }
  return { isReading, readPage, stopReading }
}

/** Chrome 中文 TTS：voices 懒加载 + cancel 后立即 speak 常失败 */
export function createRobustWebSpeechEngine() {
  const synth =
    typeof globalThis !== 'undefined' && 'speechSynthesis' in globalThis
      ? globalThis.speechSynthesis
      : null

  const pickVoice = (locale) => {
    if (!synth) return null
    const voices = synth.getVoices() || []
    const lang = (locale || 'zh-CN').toLowerCase()
    return (
      voices.find((v) => v.lang?.toLowerCase() === lang) ||
      voices.find((v) => v.lang?.toLowerCase().startsWith(lang.slice(0, 2))) ||
      voices.find((v) => /zh|chinese|中国|汉语/i.test(`${v.lang} ${v.name}`)) ||
      null
    )
  }

  if (synth) {
    synth.getVoices()
    synth.addEventListener?.('voiceschanged', () => synth.getVoices())
  }

  return {
    available: synth !== null,
    cancel: () => synth?.cancel(),
    speak: (text, options) => {
      if (!synth || !text) {
        options?.onEnd?.()
        return
      }
      synth.cancel()
      const utterance = new SpeechSynthesisUtterance(text)
      utterance.lang = options.locale || 'zh-CN'
      // 优先用商城语速表（可低于 1 倍）；上游 options.rate 会被 clamp 到 ≥1
      const rate = Number(speechRateStore.rate) || Number(options.rate) || 1
      utterance.rate = Math.min(3, Math.max(0.5, rate))
      const voice = pickVoice(options.locale)
      if (voice) utterance.voice = voice
      const { onEnd } = options
      if (onEnd) {
        let done = false
        const finish = () => {
          if (!done) {
            done = true
            onEnd()
          }
        }
        utterance.addEventListener('end', finish)
        utterance.addEventListener('error', finish)
        // Chrome 偶发不触发 end：超时兜底
        const ms = Math.min(20000, Math.max(2500, text.length * 180))
        setTimeout(finish, ms)
      }
      const kick = () => {
        try {
          synth.resume()
        } catch {
          /* ignore */
        }
        synth.speak(utterance)
      }
      // cancel 后微延迟再 speak，规避 Chrome 静默吞单
      setTimeout(kick, 40)
    }
  }
}

const speechPlugin = definePlugin({
  messages: {
    'en-US': {
      'speech.mode': 'Read mode',
      'speech.mode.continuous': 'Continuous reading, switch with {shortcut}',
      'speech.mode.point': 'Point reading, switch with {shortcut}',
      'speech.mode.empty': 'No readable content found on this page',
      'speech.mode.needVoice': 'Turn on voice before continuous reading',
      'speech.rate': 'Rate',
      'speech.rate.desc': 'Current rate {rate}x, adjust with {shortcut}',
      'speech.reading.done': 'Finished reading the page',
      'speech.voice': 'Voice',
      'speech.voice.off': 'Voice is off, enable with {shortcut}',
      'speech.voice.on': 'Voice is on, disable with {shortcut}'
    },
    'zh-CN': {
      'speech.mode': '阅读方式',
      'speech.mode.continuous': '当前为连读，切换阅读方式 {shortcut}',
      'speech.mode.point': '当前为指读，切换阅读方式 {shortcut}',
      'speech.mode.empty': '本页暂未识别到可朗读内容，已切回指读',
      'speech.mode.needVoice': '请先打开「声音开关」再使用连读',
      'speech.rate': '语速',
      'speech.rate.desc': '当前语速为 {rate} 倍，调节语速 {shortcut}',
      'speech.reading.done': '本页内容朗读完毕',
      'speech.voice': '声音开关',
      'speech.voice.off': '当前声音已关闭，开启声音 {shortcut}',
      'speech.voice.on': '当前声音已开启，关闭声音 {shortcut}'
    }
  },
  name: 'speech',
  setup(ctx) {
    const hoverDelay = ctx.options.hoverDelay ?? 150
    const shortcut = (key) => ctx.shortcuts.format({ alt: true, ctrl: true, key })
    ctx.speech.setEnabled(ctx.state.get('enabled'))
    const savedRate = Number(ctx.state.get('rate')) || 1
    speechRateStore.rate = MALL_SPEECH_RATES.includes(savedRate) ? savedRate : 1
    // 上游 setRate 最低 1；真实语速走 speechRateStore
    ctx.speech.setRate(Math.max(1, speechRateStore.rate))

    const voiceDesc = () =>
      ctx.i18n.t(ctx.speech.isEnabled() ? 'speech.voice.on' : 'speech.voice.off', {
        shortcut: shortcut('v')
      })
    const toggleVoice = () => {
      const next = !ctx.speech.isEnabled()
      ctx.speech.setEnabled(next)
      ctx.state.set('enabled', next)
      voiceBtn.update({ description: voiceDesc, pressed: next })
      ctx.ui.announce(voiceDesc())
    }
    const voiceBtn = ctx.ui.addItem({
      description: voiceDesc,
      group: 'tool',
      icon: ICON_VOICE,
      id: 'speech-voice',
      label: () => ctx.i18n.t('speech.voice'),
      onPress: toggleVoice,
      order: 20,
      pressed: ctx.speech.isEnabled()
    })

    const currentRate = () => speechRateStore.rate
    const rateDesc = () =>
      ctx.i18n.t('speech.rate.desc', {
        rate: currentRate(),
        shortcut: shortcut('k')
      })
    const cycleRate = () => {
      const rates = MALL_SPEECH_RATES
      const idx = rates.indexOf(currentRate())
      const next = rates[(idx < 0 ? 0 : idx + 1) % rates.length]
      speechRateStore.rate = next
      ctx.speech.setRate(Math.max(1, next))
      ctx.state.set('rate', next)
      rateBtn.update({ description: rateDesc })
      ctx.ui.announce(rateDesc())
    }
    const rateBtn = ctx.ui.addItem({
      description: rateDesc,
      group: 'tool',
      hideInScreenReaderMode: true,
      icon: ICON_RATE,
      id: 'speech-rate',
      label: () => ctx.i18n.t('speech.rate'),
      onPress: cycleRate,
      order: 21
    })

    const getMode = () => (ctx.state.get('mode') === 'continuous' ? 'continuous' : 'point')
    const modeDesc = () =>
      ctx.i18n.t(getMode() === 'point' ? 'speech.mode.point' : 'speech.mode.continuous', {
        shortcut: shortcut('f')
      })

    const disposeHover = createHoverReading(ctx, {
      delay: hoverDelay,
      isActive: () => getMode() === 'point'
    })
    const reading = createContinuousReading(ctx, {
      limit: ctx.options.continuousLimit ?? 0,
      onDone: () => ctx.ui.announce(ctx.i18n.t('speech.reading.done')),
      scroll: ctx.options.scrollIntoView ?? true,
      selector: ctx.options.segmentSelector ?? MALL_SEGMENT_SELECTOR
    })

    const refreshModeBtn = () => {
      modeBtn.update({
        description: modeDesc,
        pressed: getMode() === 'continuous',
        label: () =>
          getMode() === 'continuous' ? '阅读方式·连读' : '阅读方式·指读'
      })
    }

    const setMode = (mode) => {
      if (mode === 'continuous') {
        if (!ctx.speech.isEnabled() || ctx.speech.isMuted()) {
          ctx.ui.announce(ctx.i18n.t('speech.mode.needVoice'))
          ctx.state.set('mode', 'point')
          refreshModeBtn()
          return
        }
        ctx.state.set('mode', 'continuous')
        refreshModeBtn()
        ctx.ui.announce(modeDesc())
        const result = reading.readPage()
        if (!result?.ok) {
          reading.stopReading()
          ctx.state.set('mode', 'point')
          refreshModeBtn()
          ctx.ui.announce(
            ctx.i18n.t(result?.reason === 'muted' ? 'speech.mode.needVoice' : 'speech.mode.empty')
          )
        }
        return
      }
      ctx.state.set('mode', 'point')
      reading.stopReading()
      refreshModeBtn()
      ctx.ui.announce(modeDesc())
    }

    const toggleMode = () => setMode(getMode() === 'point' ? 'continuous' : 'point')

    const modeBtn = ctx.ui.addItem({
      description: modeDesc,
      group: 'tool',
      hideInScreenReaderMode: true,
      icon: ICON_MODE,
      id: 'speech-mode',
      label: () => (getMode() === 'continuous' ? '阅读方式·连读' : '阅读方式·指读'),
      onPress: toggleMode,
      order: 22,
      pressed: getMode() === 'continuous'
    })

    const stoppers = [
      ctx.state.subscribe((key, value) => {
        if (key === 'mode' && value !== 'continuous') reading.stopReading()
      }),
      ctx.events.on('speech:enabled', ({ enabled }) => {
        if (!enabled) reading.stopReading()
      }),
      ctx.events.on('screen-reader:change', ({ enabled }) => {
        if (enabled) reading.stopReading()
      }),
      ctx.events.on('state:reset', () => {
        ctx.speech.setEnabled(ctx.state.get('enabled'))
        speechRateStore.rate = 1
        ctx.speech.setRate(1)
        voiceBtn.update({ description: voiceDesc, pressed: ctx.speech.isEnabled() })
        rateBtn.update({ description: rateDesc })
        refreshModeBtn()
      })
    ]
    const unregisters = [
      ctx.shortcuts.register({
        alt: true,
        ctrl: true,
        description: () => ctx.i18n.t('speech.voice'),
        handler: toggleVoice,
        id: 'speech-voice',
        key: 'v'
      }),
      ctx.shortcuts.register({
        alt: true,
        ctrl: true,
        description: () => ctx.i18n.t('speech.rate'),
        handler: cycleRate,
        id: 'speech-rate',
        key: 'k'
      }),
      ctx.shortcuts.register({
        alt: true,
        ctrl: true,
        description: () => ctx.i18n.t('speech.mode'),
        handler: toggleMode,
        id: 'speech-mode',
        key: 'f'
      })
    ]

    return {
      api: {
        getMode,
        isReading: reading.isReading,
        readPage: () => reading.readPage(),
        setMode,
        stopReading: reading.stopReading,
        toggleVoice
      },
      dispose() {
        reading.stopReading()
        disposeHover()
        for (const stop of stoppers) stop()
        for (const unregister of unregisters) unregister()
        voiceBtn.remove()
        rateBtn.remove()
        modeBtn.remove()
        ctx.speech.cancel()
      }
    }
  },
  state: { enabled: true, mode: 'point', rate: 1 }
})

export function fixedSpeech(options = {}) {
  return configurePlugin(speechPlugin, {
    segmentSelector: MALL_SEGMENT_SELECTOR,
    ...options
  })
}
