import { defineStore } from 'pinia'
import { getRouters } from '@/api/menu'

// 后端菜单图标名（RuoYi 约定）→ Element Plus 图标组件名
export const iconMap = {
  system: 'Tools', user: 'User', peoples: 'UserFilled', 'tree-table': 'Grid', tree: 'Share',
  post: 'Postcard', dict: 'Collection', config: 'Setting', notice: 'Bell', form: 'Document',
  log: 'Document', logininfor: 'Key', online: 'Monitor', job: 'Timer', druid: 'DataLine', server: 'Cpu',
  cache: 'Coin', redis: 'Coin', list: 'List', build: 'Brush', code: 'Code', swagger: 'Link',
  sse: 'Connection', email: 'Message', table: 'Grid', date: 'Calendar', time: 'Clock',
  edit: 'Edit', message: 'ChatDotRound', password: 'Lock', search: 'Search', guide: 'Compass',
  dashboard: 'Odometer', monitor: 'DataAnalysis', chart: 'TrendCharts', 'validCode': 'CircleCheck',
  checkbox: 'Select', radio: 'Checked', input: 'Edit', cascader: 'Connection', color: 'Brush',
  'number-range': 'Sort', rate: 'Star', slider: 'Operation', switch: 'Switch',
  textarea: 'Tickets', upload: 'Upload', 'file-upload': 'UploadFilled'
}

function resolveIcon(name) {
  return iconMap[name] || 'Menu'
}

/**
 * 把后端路由数据里的 component 字符串换成真实组件。
 * Layout / ParentView / InnerLink 三个由 router 层注入（避免 store ↔ layout 循环依赖）
 * 外链菜单（path 为 http(s)://）不转组件、不注册进路由表，由侧栏直接渲染成 <a>
 */
export function filterAsyncRouter(asyncRouterMap, components, lastRouter = false, type = false) {
  return asyncRouterMap.filter(route => {
    if (type && route.children) {
      route.children = filterChildren(route.children)
    }
    if (isHttp(route.path)) {
      // 外链：只保留给侧栏渲染
      route.component = null
    } else if (route.component) {
      if (components[route.component]) {
        route.component = components[route.component]
      } else {
        route.component = loadView(route.component)
      }
    }
    if (route.meta && route.meta.icon) {
      route.meta.icon = resolveIcon(route.meta.icon)
    }
    if (route.children != null && route.children.length) {
      route.children = filterAsyncRouter(route.children, components, route, type)
    } else {
      delete route['children']
      delete route['redirect']
    }
    return true
  })
}

function isHttp(url) {
  return typeof url === 'string' && /^https?:\/\//.test(url)
}

function filterChildren(childrenMap, lastRouter = false) {
  const children = []
  childrenMap.forEach(el => {
    if (el.children && el.children.length) {
      if (el.component === 'ParentView' && !lastRouter) {
        el.children.forEach(c => {
          c.path = el.path + '/' + c.path
          if (c.children && c.children.length) {
            children.push(...filterChildren(c.children, c))
            return
          }
          children.push(c)
        })
        return
      }
    }
    if (lastRouter) {
      el.path = joinPath(lastRouter.path, el.path)
    }
    children.push(el)
  })
  return children
}

function joinPath(parent, child) {
  if (!parent) return child
  if (child.startsWith('/')) return child
  return parent.replace(/\/$/, '') + '/' + child
}

// views 下的页面组件（按需加载）
const modules = import.meta.glob('@/views/**/*.vue')

export function loadView(view) {
  const file = `/src/views/${view}.vue`
  const mod = modules[file]
  if (!mod) {
    console.error(`页面不存在: ${view}`)
    return () => import('@/views/common/404.vue')
  }
  return mod
}

const usePermissionStore = defineStore('permission', {
  state: () => ({
    routes: [],
    defaultRoutes: [],
    addRoutes: [],
    sidebarRouters: []
  }),
  actions: {
    /**
     * @param components { Layout, ParentView, InnerLink } 由调用方注入
     * @param constantRoutes 静态路由，由调用方传入（store 不 import router，避免循环依赖）
     */
    generateRoutes(components, constantRoutes) {
      return new Promise((resolve, reject) => {
        getRouters().then(res => {
          const sdata = JSON.parse(JSON.stringify(res.data))
          const rdata = JSON.parse(JSON.stringify(res.data))
          const sidebarRoutes = filterAsyncRouter(sdata, components)
          const rewriteRoutes = filterAsyncRouter(rdata, components, false, true)
          rewriteRoutes.push({ path: '/:pathMatch(.*)*', redirect: '/404', hidden: true })
          this.addRoutes = rewriteRoutes
          this.routes = constantRoutes.concat(rewriteRoutes)
          this.sidebarRouters = constantRoutes.concat(sidebarRoutes)
          this.defaultRoutes = sidebarRoutes
          resolve(rewriteRoutes)
        }).catch(reject)
      })
    }
  }
})

export default usePermissionStore
