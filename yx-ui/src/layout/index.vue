<template>
  <div class="yx-app" :class="{ expanded: !app.sidebarCollapsed }">
    <aside class="side">
      <router-link to="/index" class="brand">
        <i class="mark">愿</i>
        <b>愿现</b>
        <small>v1.0</small>
      </router-link>

      <nav class="nav">
        <div class="nav-scroll">
          <template v-for="r in menu" :key="r.path">
            <!-- 首页这类「只包着一个页面」的顶层节点：直接作为普通菜单项 -->
            <SidebarLink v-if="isWrappedPage(r)" :item="wrapItem(r)" />
            <!-- 顶层即页面（如外链）：不显示分组标题 -->
            <SidebarLink v-else-if="!hasGroup(r)" :item="r" />
            <template v-else>
              <!-- 一级标题：点击展开 / 收起 -->
              <div class="grp" :class="{ open: isOpen(r) }" :title="app.sidebarCollapsed ? groupTitle(r) : ''" @click="toggleGroup(r)">
                <el-icon class="grp-icon"><component :is="groupIcon(r)" /></el-icon>
                <span class="grp-title">{{ groupTitle(r) }}</span>
                <el-icon class="arrow"><ArrowRightBold /></el-icon>
              </div>
              <!-- 展开动画：高度 + 透明度过渡 -->
              <div class="grp-body" :class="{ open: isOpen(r) }">
                <div class="grp-inner">
                  <!-- 一级菜单；目录型子菜单（如日志管理）保留为二级分组 -->
                  <template v-for="c in visible(r.children)" :key="c.path">
                    <SidebarLink v-if="!isGroup(c)" :item="flatten(c, r)" />
                    <template v-else>
                      <div class="subgrp" :class="{ open: isOpen(c) }" @click="toggleGroup(c)">
                        <el-icon><component :is="c.meta?.icon || 'Document'" /></el-icon>
                        <span class="t">{{ c.meta?.title }}</span>
                        <el-icon class="arrow"><ArrowRightBold /></el-icon>
                      </div>
                      <div class="grp-body sub" :class="{ open: isOpen(c) }">
                        <div class="grp-inner">
                          <SidebarLink v-for="g in visible(c.children)" :key="g.path" :item="flatten(g, flatten(c, r))" sub />
                        </div>
                      </div>
                    </template>
                  </template>
                </div>
              </div>
            </template>
          </template>
        </div>
      </nav>

      <div class="sidefoot">
        <div class="av">{{ initial }}</div>
        <div class="who">
          <b>{{ user.name }}</b>
          <span>{{ roleName }}</span>
        </div>
        <button class="collapse" :title="app.sidebarCollapsed ? '展开侧栏' : '收起侧栏'" @click="app.toggleSidebar()">
          <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M15 6l-6 6 6 6"/></svg>
        </button>
      </div>
    </aside>

    <div class="main">
      <header class="top">
        <button class="ib" :title="app.sidebarCollapsed ? '展开侧栏' : '收起侧栏'" @click="app.toggleSidebar()">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="16" rx="2"/><path d="M9 4v16"/></svg>
        </button>
        <div class="crumb">
          <template v-for="(c, i) in crumbs" :key="i">
            <span v-if="i > 0" class="sep">/</span>
            <b v-if="i === crumbs.length - 1">{{ c }}</b>
            <span v-else>{{ c }}</span>
          </template>
        </div>
        <span class="sp" />
        <button class="cmdk-trigger" @click="command.toggle(true)">
          <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>
          搜索或跳转
          <span class="kbd">Ctrl K</span>
        </button>
        <button class="ib" title="切换明暗主题" @click="toggleTheme">
          <svg v-if="isDark" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"><circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"/></svg>
          <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12.8A9 9 0 1 1 11.2 3a7 7 0 0 0 9.8 9.8z"/></svg>
        </button>
        <el-dropdown trigger="click" @command="onCommand">
          <div class="av" :title="user.name">{{ initial }}</div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </header>

      <section class="content">
        <router-view v-slot="{ Component }">
          <keep-alive :include="cached">
            <component :is="Component" :key="route.path" />
          </keep-alive>
        </router-view>
      </section>
    </div>

    <CommandPalette />
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import useAppStore from '@/store/modules/app'
import useUserStore from '@/store/modules/user'
import usePermissionStore from '@/store/modules/permission'
import useCommandStore from '@/store/modules/command'
import { toggleTheme, getTheme } from '@/utils/theme'
import { isExternal } from '@/utils/yx'
import SidebarLink from './components/SidebarLink.vue'
import CommandPalette from '@/components/YxCommandPalette/index.vue'

const app = useAppStore()
const user = useUserStore()
const permission = usePermissionStore()
const command = useCommandStore()
const route = useRoute()
const router = useRouter()

const isDark = computed(() => getTheme() === 'dark')

/** 侧栏数据：静态路由里的首页 + 后端菜单 */
const menu = computed(() => permission.sidebarRouters.filter(r => !r.hidden))
const visible = children => (children || []).filter(c => !c.hidden)
const groupTitle = r => r.meta?.title || ''
/** 分组图标：优先使用菜单配置；缺失时按分组标题兜底，保证折叠态可识别 */
const groupIcon = r => {
  if (r.meta?.icon) return r.meta.icon
  const title = groupTitle(r)
  if (title.includes('系统管理')) return 'Setting'
  if (title.includes('系统监控')) return 'Monitor'
  if (title.includes('系统工具')) return 'Tools'
  if (title.includes('业务')) return 'Management'
  return 'Folder'
}
/** 是否为「分组」节点：Layout 目录或 ParentView 子目录（下面挂的是页面） */
const isGroup = r => !!r.children && r.children.length > 0 && !isExternalLink(r)
const hasGroup = r => isGroup(r)
/** 没有标题、只包着一个页面的顶层节点（如首页）：当作普通菜单项 */
function isWrappedPage(r) {
  const kids = visible(r.children)
  return !r.meta?.title && kids.length === 1 && !isGroup(kids[0]) && !isExternalLink(kids[0])
}
function wrapItem(r) {
  const c = visible(r.children)[0]
  return c.path.startsWith('/') ? c : { ...c, path: r.path.replace(/\/$/, '') + '/' + c.path }
}
/** 子菜单 path 是相对的，拼上父级；父级为单层包裹时直接用子级 */
const flatten = (c, r) => {
  if (c.path.startsWith('/')) return c
  return { ...c, path: r.path.replace(/\/$/, '') + '/' + c.path }
}
function isExternalLink(r) {
  return !!r.meta?.link && isExternal(r.meta.link)
}

/** 一级标题展开状态：默认全展开；收起的分组若包含当前页面则自动展开 */
const closedGroups = ref([])
const groupKey = r => r.path
const isOpen = r => !closedGroups.value.includes(groupKey(r))
function toggleGroup(r) {
  // 侧栏收起时：先展开侧栏，并把该分组打开
  if (app.sidebarCollapsed) {
    closedGroups.value = closedGroups.value.filter(x => x !== groupKey(r))
    app.toggleSidebar()
    return
  }
  const k = groupKey(r)
  closedGroups.value = isOpen(r) ? [...closedGroups.value, k] : closedGroups.value.filter(x => x !== k)
}
watch(() => route.path, () => {
  if (!closedGroups.value.length) return
  const walk = (rs, parent) => (rs || []).some(r => {
    const full = r.path.startsWith('/') ? r.path : (parent ? parent.replace(/\/$/, '') + '/' + r.path : r.path)
    if (r.children && r.children.length) return walk(r.children, full)
    return route.path === full || route.path.startsWith(full + '/')
  })
  closedGroups.value = closedGroups.value.filter(k => {
    const g = findGroup(menu.value, k)
    return g ? !walk(g.children, g.path) : false
  })
}, { immediate: true })
function findGroup(rs, key) {
  for (const r of rs || []) {
    if (groupKey(r) === key) return r
    const hit = findGroup(r.children, key)
    if (hit) return hit
  }
  return null
}

const initial = computed(() => (user.name || 'Y').slice(0, 1).toUpperCase())
const roleName = computed(() => (user.roles && user.roles.length ? user.roles.join(' / ') : ''))

/** 面包屑：沿菜单树找到当前页面的祖先链（支持多级子菜单） */
const crumbs = computed(() => {
  let chain = null
  const walk = (rs, parent, titles) => {
    if (chain) return
    ;(rs || []).forEach(r => {
      if (chain || r.hidden) return
      const full = r.path.startsWith('/') ? r.path : (parent ? parent.replace(/\/$/, '') + '/' + r.path : r.path)
      const next = [...titles]
      if (r.meta?.title && r.component !== 'Layout') next.push(r.meta.title)
      if (r.children && r.children.length) {
        walk(r.children, full, next)
      } else if (full !== '/index' && (route.path === full || route.path.startsWith(full + '/'))) {
        chain = next
      }
    })
  }
  walk(permission.sidebarRouters, '', [])
  const list = chain || []
  if (route.path === '/index') list.unshift('首页')
  if (!list.length) list.push(route.meta?.title || '')
  return list.filter(Boolean)
})

/** 需要缓存的页面 name（菜单 noCache 为 false 时缓存） */
const cached = computed(() => {
  const names = []
  const walk = rs => rs.forEach(r => {
    if (r.name && r.meta && r.meta.noCache === false) names.push(r.name)
    if (r.children) walk(r.children)
  })
  walk(permission.sidebarRouters)
  return names
})

async function onCommand(cmd) {
  if (cmd === 'profile') {
    router.push('/profile/user')
  } else if (cmd === 'logout') {
    try {
      await ElMessageBox.confirm('确定注销并退出系统吗？', '系统提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
      await user.logOut()
      router.push('/login')
    } catch (e) { /* 取消 */ }
  }
}

// 全局 Ctrl/⌘ + K 打开命令面板
const onKey = e => {
  if ((e.ctrlKey || e.metaKey) && (e.key === 'k' || e.key === 'K')) {
    e.preventDefault()
    command.toggle()
  }
}
window.addEventListener('keydown', onKey)
</script>

<style scoped lang="scss">
.yx-app { display: grid; grid-template-columns: var(--yx-side-collapsed) 1fr; height: 100vh; transition: grid-template-columns var(--yx-d-slide) var(--yx-ease); }
.yx-app.expanded { grid-template-columns: var(--yx-side-expanded) 1fr; }

/* 侧栏 */
.side { border-right: 1px solid var(--yx-line); display: flex; flex-direction: column; background: var(--yx-bg); overflow: hidden; }
.brand { height: var(--yx-topbar-h); display: flex; align-items: center; gap: 10px; padding: 0 14px; border-bottom: 1px solid var(--yx-line); white-space: nowrap; color: var(--yx-text); text-decoration: none; }
.brand .mark { width: 28px; height: 28px; border-radius: 8px; background: var(--yx-accent); color: var(--yx-on-accent); display: grid; place-items: center; font-style: normal; font-size: 13px; font-weight: var(--yx-fw-medium); flex: none; }
.brand b { font-weight: var(--yx-fw-medium); font-size: 14px; opacity: 0; width: 0; overflow: hidden; transition: opacity 0.25s; }
.yx-app.expanded .brand b { opacity: 1; width: auto; transition-delay: 0.1s; }
.brand small { font-family: var(--yx-mono); font-size: 10.5px; color: var(--yx-text-3); opacity: 0; transition: opacity 0.25s; }
.yx-app.expanded .brand small { opacity: 1; transition-delay: 0.15s; }

.nav { flex: 1; overflow: hidden; }
.nav-scroll { height: 100%; overflow-y: auto; overflow-x: hidden; padding: 10px 8px; }
/* 一级标题：可点击展开 / 收起 */
.grp { display: flex; align-items: center; gap: 8px; height: 40px; padding: 0 10px; margin-top: 6px; border-radius: var(--yx-r-s); font-family: var(--yx-mono); font-size: 12.5px; font-weight: var(--yx-fw-medium); letter-spacing: 0.07em; text-transform: uppercase; color: var(--yx-text); white-space: nowrap; cursor: pointer; user-select: none; transition: background var(--yx-d-hover), color var(--yx-d-hover); }
.grp:first-child { margin-top: 0; }
.grp:hover { background: var(--yx-panel-2); }
.grp-icon { flex: none; font-size: 16px; color: var(--yx-text-2); }
.grp-title { overflow: hidden; text-overflow: ellipsis; }
.grp .arrow { margin-left: auto; font-size: 11px; color: var(--yx-text-3); transition: transform 320ms var(--yx-ease); }
.grp.open .arrow { transform: rotate(90deg); }
.yx-app:not(.expanded) .grp { padding: 0; justify-content: center; }
.yx-app:not(.expanded) .grp .grp-title, .yx-app:not(.expanded) .grp .arrow { display: none; }
.yx-app:not(.expanded) .grp .grp-icon { color: var(--yx-text-2); }
/* 展开动画：grid 行高 0fr → 1fr，按内容真实高度平滑过渡；内容随之上浮淡入 */
.grp-body { display: grid; grid-template-rows: 0fr; transition: grid-template-rows 320ms var(--yx-ease); }
.grp-body.open { grid-template-rows: 1fr; }
.grp-inner { min-height: 0; overflow: hidden; transform: translateY(-6px); opacity: 0; transition: transform 320ms var(--yx-ease), opacity 240ms ease; }
.grp-body.open .grp-inner { transform: none; opacity: 1; transition-delay: 60ms; }
/* 目录型子菜单（如日志管理）：与普通菜单项同款，带展开箭头 */
.subgrp { display: flex; align-items: center; gap: 11px; height: 36px; padding: 0 10px; margin: 2px 0; border-radius: var(--yx-r-s); color: var(--yx-text-2); cursor: pointer; white-space: nowrap; user-select: none; font-size: 13px; transition: background var(--yx-d-hover), color var(--yx-d-hover); }
.subgrp:hover { background: var(--yx-panel-2); color: var(--yx-text); }
.subgrp > .el-icon:first-child { flex: none; font-size: 16px; }
.subgrp .t { flex: 1; overflow: hidden; text-overflow: ellipsis; }
.subgrp .arrow { font-size: 11px; color: var(--yx-text-3); transition: transform 320ms var(--yx-ease); }
.subgrp.open .arrow { transform: rotate(90deg); }
/* 收起态：只留图标，与普通菜单项对齐 */
.yx-app:not(.expanded) .subgrp { padding: 0; justify-content: center; }
.yx-app:not(.expanded) .subgrp .t, .yx-app:not(.expanded) .subgrp .arrow { display: none; }
/* 二级页面项：缩进一级 */
:deep(.item.sub) { padding-left: 33px; }
.yx-app:not(.expanded) :deep(.item.sub) { padding-left: 10px; }

:deep(.item) { display: flex; align-items: center; gap: 11px; height: 36px; padding: 0 10px; margin: 2px 0; border-radius: var(--yx-r-s); color: var(--yx-text-2); cursor: pointer; white-space: nowrap; position: relative; text-decoration: none; font-size: 13px; transition: background var(--yx-d-hover), color var(--yx-d-hover); }
:deep(.item .el-icon) { flex: none; font-size: 16px; margin: 0 auto; transition: margin 0.2s; }
.yx-app.expanded :deep(.item .el-icon) { margin: 0; }
:deep(.item:hover) { background: var(--yx-panel-2); color: var(--yx-text); }
:deep(.item .t) { flex: 1; overflow: hidden; text-overflow: ellipsis; opacity: 0; transition: opacity 0.2s; }
.yx-app.expanded :deep(.item .t) { opacity: 1; transition-delay: 0.1s; }
:deep(.item.on) { background: var(--yx-panel-2); color: var(--yx-text); }
:deep(.item.on::before) { content: ''; position: absolute; left: -8px; top: 10px; bottom: 10px; width: 2px; border-radius: 2px; background: var(--yx-accent); }

.sidefoot { border-top: 1px solid var(--yx-line); padding: 10px; display: flex; align-items: center; gap: 10px; white-space: nowrap; }
.av { width: 30px; height: 30px; border-radius: 50%; background: var(--yx-panel-3); display: grid; place-items: center; font-size: 12px; color: var(--yx-text); flex: none; cursor: default; }
.sidefoot .who { opacity: 0; width: 0; overflow: hidden; transition: opacity 0.2s; }
.yx-app.expanded .sidefoot .who { opacity: 1; width: auto; transition-delay: 0.12s; }
.sidefoot .who b { display: block; font-weight: var(--yx-fw-medium); font-size: 12.5px; line-height: 1.3; color: var(--yx-text); }
.sidefoot .who span { font-size: 11px; color: var(--yx-text-3); }
.collapse { margin-left: auto; width: 26px; height: 26px; border-radius: 6px; border: 1px solid var(--yx-line-2); background: transparent; color: var(--yx-text-3); display: grid; place-items: center; flex: none; cursor: pointer; transition: background var(--yx-d-hover), color var(--yx-d-hover); }
.collapse:hover { background: var(--yx-panel-2); color: var(--yx-text); }
.sidefoot .collapse svg { transition: transform var(--yx-d-slide) var(--yx-ease); }
.yx-app.expanded .collapse svg { transform: rotate(180deg); }

/* 主区 */
.main { display: flex; flex-direction: column; min-width: 0; position: relative; }
.top > .ib svg { transition: transform var(--yx-d-slide) var(--yx-ease); }
.yx-app.expanded .top > .ib svg { transform: rotate(180deg); }
.top { height: var(--yx-topbar-h); border-bottom: 1px solid var(--yx-line); display: flex; align-items: center; padding: 0 20px; gap: 14px; flex: none; }
.crumb { display: flex; align-items: center; gap: 8px; color: var(--yx-text-3); font-size: 13px; }
.crumb b { color: var(--yx-text); font-weight: var(--yx-fw-medium); }
.crumb .sep { color: var(--yx-text-3); }
.sp { flex: 1; }
.cmdk-trigger { display: flex; align-items: center; gap: 10px; border: 1px solid var(--yx-line-2); border-radius: 8px; padding: 6px 6px 6px 11px; color: var(--yx-text-3); font-size: 12.5px; background: var(--yx-panel); cursor: pointer; font-family: inherit; transition: border-color var(--yx-d-hover); }
.cmdk-trigger:hover { border-color: var(--yx-text-3); }
.content { flex: 1; overflow: auto; padding: 22px 28px 40px; }
</style>
