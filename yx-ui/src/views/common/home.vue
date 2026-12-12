<template>
  <div class="yx-home">
    <div class="page-head">
      <div>
        <h1>{{ greeting }}，{{ user.name }}</h1>
        <p>今天是 {{ today }}。左侧进入各模块，或按 <span class="kbd">Ctrl K</span> 直达。</p>
      </div>
      <div class="btns">
        <a class="btn pri" href="/ai-chat" target="_blank" rel="noopener">
          <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3l1.9 5.1L19 10l-5.1 1.9L12 17l-1.9-5.1L5 10l5.1-1.9z"/><path d="M19 15l.9 2.1L22 18l-2.1.9L19 21l-.9-2.1L16 18l2.1-.9z"/></svg>
          AI 会话
        </a>
      </div>
    </div>

    <div class="metrics">
      <div class="metric"><span class="lbl">当前角色</span><b class="mono">{{ roleText }}</b><span>{{ user.roles.length }} 个角色</span></div>
      <div class="metric"><span class="lbl">权限标识</span><b class="mono">{{ user.permissions.length }}</b><span>{{ allAccess ? '拥有全部权限' : '按角色分配' }}</span></div>
      <div class="metric"><span class="lbl">可访问菜单</span><b class="mono">{{ menuCount }}</b><span>来自后端动态路由</span></div>
      <div class="metric"><span class="lbl">主题</span><b>{{ isDark ? '暗色' : '明亮' }}</b><span>顶栏可切换</span></div>
    </div>

    <div class="panel quick">
      <div class="quick-head"><span class="lbl">快捷入口</span></div>
      <div class="quick-grid">
        <router-link v-for="p in quickPages" :key="p.path" :to="p.path" class="qi">
          <el-icon><component :is="p.icon || 'Document'" /></el-icon>
          <span>{{ p.title }}</span>
          <small class="mono dim">{{ p.path }}</small>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import useUserStore from '@/store/modules/user'
import usePermissionStore from '@/store/modules/permission'
import { getTheme } from '@/utils/theme'

const user = useUserStore()
const permission = usePermissionStore()

const now = new Date()
const greeting = computed(() => {
  const h = now.getHours()
  if (h < 6) return '夜深了'
  if (h < 12) return '早上好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})
const today = computed(() => `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`)
const roleText = computed(() => (user.roles || []).join(' / ') || '-')
const allAccess = computed(() => user.permissions.includes('*:*:*'))
const isDark = computed(() => getTheme() === 'dark')

/** 所有可见的叶子页面 */
const pages = computed(() => {
  const list = []
  const walk = (rs, parent) => rs.forEach(r => {
    if (r.hidden) return
    const full = r.path.startsWith('/') ? r.path : (parent ? parent.replace(/\/$/, '') + '/' + r.path : r.path)
    if (r.children && r.children.length) walk(r.children, full)
    else if (r.meta?.title && full !== '/index') list.push({ path: full, title: r.meta.title, icon: r.meta.icon })
  })
  walk(permission.sidebarRouters, '')
  return list
})
const menuCount = computed(() => pages.value.length)
const quickPages = computed(() => pages.value.filter(p => !p.path.startsWith('/http')).slice(0, 12))
</script>

<style scoped lang="scss">
.metrics { display: grid; grid-template-columns: repeat(4, 1fr); gap: 18px; margin-bottom: 20px; }
.quick { padding: 16px; }
.quick-head { margin-bottom: 14px; }
.quick-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(160px, 1fr)); gap: 8px; }
.qi { display: flex; flex-direction: column; gap: 6px; padding: 12px; border: 1px solid var(--yx-line); border-radius: var(--yx-r-s); color: var(--yx-text); text-decoration: none; transition:background var(--yx-d-hover), border-color var(--yx-d-hover); }
.qi:hover { background: var(--yx-panel-2); border-color: var(--yx-line-2); }
.qi .el-icon { font-size: 18px; color: var(--yx-text-2); }
.qi span { font-size: 13px; }
.qi small { font-size: 10.5px; }
@media (max-width: 960px) { .metrics { grid-template-columns: 1fr 1fr; } }
</style>
