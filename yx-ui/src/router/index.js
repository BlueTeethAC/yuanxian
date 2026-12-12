import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/layout/index.vue'

/**
 * 静态路由：不依赖后端菜单
 */
export const constantRoutes = [
  {
    path: '/redirect',
    component: Layout,
    hidden: true,
    children: [
      { path: '/redirect/:path(.*)', component: () => import('@/views/common/redirect.vue') }
    ]
  },
  {
    path: '/login',
    component: () => import('@/views/login/index.vue'),
    hidden: true
  },
  {
    path: '/register',
    component: () => import('@/views/register/index.vue'),
    hidden: true
  },
  // AI 会话：独立全屏页，不嵌在后台框架里，由首页 / AI 配置页的按钮在新标签页打开
  {
    path: '/ai-chat',
    name: 'AiChat',
    component: () => import('@/views/ai/chat/index.vue'),
    hidden: true
  },
  {
    path: '/:pathMatch(.*)*',
    component: () => import('@/views/common/404.vue'),
    hidden: true
  },
  {
    path: '',
    component: Layout,
    redirect: '/index',
    children: [
      { path: 'index', component: () => import('@/views/common/home.vue'), name: 'Index', meta: { title: '首页', icon: 'Odometer' } }
    ]
  },
  {
    path: '/profile',
    component: Layout,
    hidden: true,
    children: [
      { path: 'user', component: () => import('@/views/common/profile.vue'), name: 'Profile', meta: { title: '个人中心' } }
    ]
  },
  {
    path: '/404',
    component: () => import('@/views/common/404.vue'),
    hidden: true
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
  scrollBehavior: () => ({ top: 0 })
})

export default router
