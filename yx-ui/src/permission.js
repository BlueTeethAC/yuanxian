import router, { constantRoutes } from './router'
import Layout from '@/layout/index.vue'
import ParentView from '@/components/ParentView.vue'
import InnerLink from '@/layout/components/InnerLink.vue'
import useUserStore from '@/store/modules/user'
import usePermissionStore from '@/store/modules/permission'
import { ElMessage } from 'element-plus'
import { getToken } from '@/utils/auth'
import { relogin, safeRedirect } from '@/utils/yx'

const whiteList = ['/login', '/register']

// 后端路由里的三种外壳组件，在这里注入给 store（store 不直接 import layout，避免循环依赖）
const shellComponents = { Layout, ParentView, InnerLink }

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} · 愿现` : '愿现 Manifest'
  if (getToken()) {
    if (to.path === '/login') {
      // 已登录访问登录页：优先回到 redirect 指定的页面，否则进首页
      next({ path: safeRedirect(to.query.redirect) })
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
          // token 失效或获取用户信息失败：清掉登录态，回登录页并在登录后回到原页面
          relogin.show = false
          try { await useUserStore().logOut() } catch (e) {}
          ElMessage.error(typeof err === 'string' ? err : (err?.message || '登录状态已失效，请重新登录'))
          next(`/login?redirect=${encodeURIComponent(to.fullPath)}`)
        }
      } else {
        next()
      }
    }
  } else {
    if (whiteList.includes(to.path)) {
      next()
    } else {
      next(`/login?redirect=${encodeURIComponent(to.fullPath)}`)
    }
  }
})
