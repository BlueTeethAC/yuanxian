<template>
  <div v-if="command.open" class="cmdk" @mousedown.self="close">
    <div class="cmdbox" role="dialog" aria-label="命令面板">
      <div class="cmdin">
        <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>
        <input ref="inputRef" v-model="query" placeholder="输入页面或操作…" @keydown.down.prevent="move(1)" @keydown.up.prevent="move(-1)" @keydown.enter.prevent="run" @keydown.esc.prevent="close">
        <span class="kbd">Esc</span>
      </div>
      <div class="cmdlist">
        <template v-for="g in groups" :key="g.title">
          <div class="lbl">{{ g.title }}</div>
          <div v-for="it in g.items" :key="it.key" class="ci" :class="{ hot: it.key === hotKey }" @mouseenter="hotKey = it.key" @click="exec(it)">
            <el-icon><component :is="it.icon || 'Document'" /></el-icon>
            <span>{{ it.label }}</span>
            <span class="sp" />
            <span v-if="it.hint" class="mono dim">{{ it.hint }}</span>
          </div>
        </template>
        <div v-if="!groups.length" class="empty dim">没有匹配的结果</div>
      </div>
      <div class="cmdf"><span>↑↓ 选择</span><span>↵ 打开</span><span>Esc 关闭</span></div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import useCommandStore from '@/store/modules/command'
import usePermissionStore from '@/store/modules/permission'

const command = useCommandStore()
const permission = usePermissionStore()
const router = useRouter()

const query = ref('')
const hotKey = ref(null)
const inputRef = ref(null)

/** 候选项：页面（后端菜单）+ 当前页面注册的操作 */
const items = computed(() => {
  const pages = []
  const walk = (rs, parent) => rs.forEach(r => {
    if (r.hidden) return
    const full = r.path.startsWith('/') ? r.path : (parent ? parent.replace(/\/$/, '') + '/' + r.path : r.path)
    if (r.children && r.children.length) {
      walk(r.children, full)
    } else if (r.meta?.title) {
      pages.push({ key: 'p:' + full, label: r.meta.title, hint: full, icon: r.meta.icon || 'Document', run: () => router.push(full) })
    }
  })
  walk(permission.sidebarRouters, '')
  const actions = command.pageActions.map(a => ({ ...a, key: 'a:' + a.label, run: a.run }))
  return [...actions, ...pages]
})

const groups = computed(() => {
  const q = query.value.trim().toLowerCase()
  const hit = it => !q || it.label.toLowerCase().includes(q) || (it.hint || '').toLowerCase().includes(q)
  const acts = items.value.filter(it => it.key.startsWith('a:') && hit(it))
  const pages = items.value.filter(it => it.key.startsWith('p:') && hit(it))
  const g = []
  if (acts.length) g.push({ title: '操作', items: acts })
  if (pages.length) g.push({ title: '页面', items: pages })
  return g
})

const flat = computed(() => groups.value.flatMap(g => g.items))

watch(() => command.open, async v => {
  if (v) {
    query.value = ''
    hotKey.value = flat.value[0]?.key || null
    await nextTick()
    inputRef.value?.focus()
  }
})
watch(flat, f => { if (!f.some(it => it.key === hotKey.value)) hotKey.value = f[0]?.key || null })

function move(step) {
  const idx = flat.value.findIndex(it => it.key === hotKey.value)
  const next = Math.min(flat.value.length - 1, Math.max(0, idx + step))
  hotKey.value = flat.value[next]?.key || null
}
function run() {
  const it = flat.value.find(it => it.key === hotKey.value)
  if (it) exec(it)
}
function exec(it) {
  close()
  it.run && it.run()
}
function close() { command.toggle(false) }
</script>

<style scoped lang="scss">
.cmdk { position: fixed; inset: 0; background: var(--yx-overlay); display: flex; align-items: flex-start; justify-content: center; padding-top: 14vh; z-index: 2000; }
.cmdbox { width: var(--yx-cmdk-w); max-width: 92vw; background: var(--yx-panel); border: 1px solid var(--yx-line-2); border-radius: var(--yx-r-l); overflow: hidden; animation: yx-up 0.25s var(--yx-ease); }
@keyframes yx-up { from { opacity: 0; transform: translateY(8px) scale(0.985); } to { opacity: 1; transform: none; } }
.cmdin { display: flex; align-items: center; gap: 11px; padding: 14px 16px; border-bottom: 1px solid var(--yx-line); color: var(--yx-text-3); }
.cmdin input { flex: 1; background: transparent; border: 0; color: var(--yx-text); font-size: 14px; font-family: inherit; outline: none; }
.cmdlist { max-height: 340px; overflow: auto; padding: 6px; }
.cmdlist .lbl { padding: 8px 10px 4px; }
.ci { display: flex; align-items: center; gap: 11px; padding: 8px 10px; border-radius: 8px; color: var(--yx-text-2); font-size: 13px; cursor: pointer; }
.ci:hover, .ci.hot { background: var(--yx-panel-3); color: var(--yx-text); }
.ci .el-icon { color: var(--yx-text-3); }
.ci .sp { flex: 1; }
.empty { padding: 16px 10px; font-size: 12.5px; }
.cmdf { display: flex; gap: 14px; padding: 9px 16px; border-top: 1px solid var(--yx-line); font-size: 11px; color: var(--yx-text-3); font-family: var(--yx-mono); }
</style>
