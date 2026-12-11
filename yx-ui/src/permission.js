import router, { constantRoutes } from './router'
import Layout from '@/layout/index.vue'
import ParentView from '@/components/ParentView.vue'
import InnerLink from '@/layout/components/InnerLink.vue'
import useUserStore from '@/store/modules/user'
import usePermissionStore from '@/store/modules/permission'
import { ElMessage } from 'element-plus'
import { getToken } from '@/utils/auth'
import { relogin } from '@/utils/yx'

const whiteList = ['/login', '/register']

// 后端路由里的三种外壳组件，在这里注入给 store（store 不直接 import layout，避免循环依赖）
const shellComponents = { Layout, ParentView, InnerLink }

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} · 愿现` : '愿现 Manifest'
  if (getToken()) {
    if (to.path === '/login') {
      next({ path: '/' })
    } else {
      // 已登录但还没拉过用户信息 → 拉信息、生成路由
      if (useUserStore().roles.length === 0) {
        relogin.show = true
        try {
          await useUserStore().getInfo()
          relogin.show = false
          const accessRoutes = await usePermissionStore().generateRoutes(shellComponents, constantRoutes)
          // 外链菜单（component 为空）不注册进路由表
          accessRoutes.filter(r => r.component).forEach(r => router.addRoute(r))
          next({ ...to, replace: true })
        } catch (err) {
          try { await useUserStore().logOut() } catch (e) {}
          ElMessage.error(typeof err === 'string' ? err : (err?.message || '获取用户信息失败'))
          next({ path: '/' })
        }
      } else {
        next()
      }
    }
  } else {
    if (whiteList.includes(to.path)) {
      next()
    } else {
      next(`/login?redirect=${to.fullPath}`)
    }
  }
})
