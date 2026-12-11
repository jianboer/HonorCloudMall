/**
 * 修复版十字线：重置后再开会叠线。
 * 上游 npm 版 toggle 只 apply、不订阅 state.reset，导致重置后 DOM 残留。
 */
import { configurePlugin, definePlugin, pageVar } from 'a11y-now'

const ICON =
  '<svg viewBox="0 0 24 24"><path d="M11 2h2v9h9v2h-9v9h-2v-9H2v-2h9V2Z"/></svg>'

const crosshairPlugin = definePlugin({
  messages: {
    'en-US': {
      'crosshair.label': 'Crosshair',
      'crosshair.off': 'Crosshair is off, enable with {shortcut}',
      'crosshair.on': 'Crosshair is on, disable with {shortcut}'
    },
    'zh-CN': {
      'crosshair.label': '十字线',
      'crosshair.off': '当前十字线已关闭，开启十字线 {shortcut}',
      'crosshair.on': '当前十字线已开启，关闭十字线 {shortcut}'
    }
  },
  name: 'crosshair',
  setup(ctx) {
    const thickness = ctx.options.thickness ?? 2
    let horizontal = null
    let vertical = null
    let frame = 0

    const isEnabled = () => ctx.state.get('enabled')
    const describe = () =>
      ctx.i18n.t(isEnabled() ? 'crosshair.on' : 'crosshair.off', {
        shortcut: ctx.shortcuts.format({ alt: true, ctrl: true, key: 'n' })
      })

    const shadow = document.querySelector('a11y-now-host')?.shadowRoot ?? null

    function lineStyle(el, axis) {
      el.dataset.a11yCrosshair = axis
      el.style.position = 'fixed'
      el.style.pointerEvents = 'none'
      el.style.zIndex = 'var(--a11y-z-index, 2147483000)'
      el.style.background = `var(${pageVar('cursor-color')}, #ffd700)`
      if (axis === 'x') {
        el.style.insetInline = '0'
        el.style.blockSize = `${thickness}px`
      } else {
        el.style.insetBlock = '0'
        el.style.inlineSize = `${thickness}px`
      }
    }

    function onMove(event) {
      if (frame) return
      frame = requestAnimationFrame(() => {
        frame = 0
        if (horizontal) horizontal.style.insetBlockStart = `${event.clientY}px`
        if (vertical) vertical.style.insetInlineStart = `${event.clientX}px`
      })
    }

    function teardown() {
      window.removeEventListener('mousemove', onMove)
      if (frame) {
        cancelAnimationFrame(frame)
        frame = 0
      }
      horizontal?.remove()
      vertical?.remove()
      horizontal = null
      vertical = null
      // 清掉重置后残留的旧线（无 data 标记的上游残留）
      if (shadow) {
        shadow.querySelectorAll('[data-a11y-crosshair]').forEach((el) => el.remove())
        ;[...shadow.querySelectorAll('div')].forEach((el) => {
          if (
            el.style.pointerEvents === 'none' &&
            el.style.position === 'fixed' &&
            (el.style.blockSize || el.style.inlineSize) &&
            (el.style.insetInline === '0' || el.style.insetBlock === '0')
          ) {
            el.remove()
          }
        })
      }
    }

    function apply(enabled) {
      teardown()
      if (!(enabled && shadow)) return
      horizontal = document.createElement('div')
      vertical = document.createElement('div')
      lineStyle(horizontal, 'x')
      lineStyle(vertical, 'y')
      shadow.append(horizontal, vertical)
      window.addEventListener('mousemove', onMove)
    }

    function toggle() {
      const next = !isEnabled()
      ctx.state.set('enabled', next)
      ctx.ui.announce(describe())
    }

    const button = ctx.ui.addItem({
      description: describe,
      group: 'tool',
      hideInScreenReaderMode: true,
      icon: ICON,
      id: 'crosshair',
      label: () => ctx.i18n.t('crosshair.label'),
      onPress: toggle,
      order: 51,
      pressed: isEnabled()
    })

    const unregister = ctx.shortcuts.register({
      alt: true,
      ctrl: true,
      description: () => ctx.i18n.t('crosshair.label'),
      handler: toggle,
      id: 'crosshair',
      key: 'n'
    })

    if (isEnabled()) apply(true)

    const stopState = ctx.state.subscribe((key) => {
      if (key === 'enabled') {
        apply(isEnabled())
        button.update({ description: describe, pressed: isEnabled() })
      }
    })

    return {
      api: { isEnabled, toggle },
      dispose() {
        stopState()
        apply(false)
        unregister()
        button.remove()
      }
    }
  },
  state: { enabled: false }
})

export function fixedCrosshair(options = {}) {
  return configurePlugin(crosshairPlugin, options)
}
