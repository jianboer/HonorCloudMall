import { createApp, h } from 'vue'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import { ElConfigProvider, ElLoading } from 'element-plus'
import 'element-plus/dist/index.css'
import './styles/theme.css'
import App from './App.vue'
import router from './router'
import { initA11y } from './a11y'

const app = createApp({
  render: () => h(ElConfigProvider, { locale: zhCn }, () => h(App)),
})
app.use(ElLoading).use(router)
router.isReady().then(() => {
  app.mount('#app')
  initA11y()
})
