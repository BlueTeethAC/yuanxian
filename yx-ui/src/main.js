import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import * as Icons from '@element-plus/icons-vue'
import 'element-plus/dist/index.css'
import '@/assets/styles/index.scss'
import App from './App.vue'
import router from './router'
import pinia from './store'
import directive from './directive'
import { initTheme } from '@/utils/theme'
import './permission'

const app = createApp(App)

// 全局注册 Element Plus 图标，模板里可直接 <el-icon><Plus /></el-icon>
for (const [name, comp] of Object.entries(Icons)) {
  app.component(name, comp)
}

app.use(pinia)
app.use(router)
app.use(ElementPlus, { locale: zhCn, size: 'default' })
app.use(directive)
initTheme()

app.mount('#app')
