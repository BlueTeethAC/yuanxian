<template>
  <Transition name="yx-drawer-fade" @after-leave="emit('closed')">
    <div v-if="modelValue" class="yx-drawer-mask" @mousedown.self="close">
      <Transition name="yx-drawer-slide" appear>
        <aside v-if="modelValue" class="yx-drawer" :style="{ width }" role="dialog" aria-modal="true" @keydown.esc.stop="close">
          <div class="dhead">
            <div class="dhead-main">
              <div v-if="$slots.title" class="dtitle"><slot name="title" /></div>
              <div v-else class="dtitle">
                <span v-if="initial" class="dav">{{ initial }}</span>
                <div>
                  <h2>{{ title }}</h2>
                  <div v-if="subtitle" class="sub mono">{{ subtitle }}</div>
                </div>
              </div>
            </div>
            <button class="ib" title="关闭 (Esc)" @click="close">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><path d="M6 6l12 12M18 6L6 18"/></svg>
            </button>
          </div>
          <div class="dbody"><slot /></div>
          <div v-if="$slots.footer" class="dfoot"><slot name="footer" /></div>
        </aside>
      </Transition>
    </div>
  </Transition>
</template>

<script setup>
import { watch, onMounted, onBeforeUnmount } from 'vue'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  title: { type: String, default: '' },
  // 副标题（用户名、创建时间等）
  subtitle: { type: String, default: '' },
  // 头像块文字，取首字
  initial: { type: String, default: '' },
  width: { type: String, default: 'var(--yx-drawer-w)' },
  // 关闭前确认（表单有改动时用）
  beforeClose: { type: Function, default: null }
})
const emit = defineEmits(['update:modelValue', 'closed'])

async function close() {
  if (props.beforeClose) {
    const ok = await props.beforeClose()
    if (!ok) return
  }
  emit('update:modelValue', false)
}

// Esc 关闭
const onKey = e => { if (e.key === 'Escape' && props.modelValue) { e.stopPropagation(); close() } }
watch(() => props.modelValue, v => {
  if (v) window.addEventListener('keydown', onKey, true)
  else window.removeEventListener('keydown', onKey, true)
})
onMounted(() => { if (props.modelValue) window.addEventListener('keydown', onKey, true) })
onBeforeUnmount(() => window.removeEventListener('keydown', onKey, true))
</script>

<style scoped lang="scss">
/* 遮罩用 fixed 并偏移侧栏宽度：只盖内容区，且不依赖父级定位上下文（路由组件早于布局挂载，不能用 Teleport）。
   侧栏收起时的 left 由全局样式 .yx-app:not(.expanded) .yx-drawer-mask 覆盖 */
.yx-drawer-mask {
  position: fixed; top: 0; right: 0; bottom: 0; left: var(--yx-side-expanded);
  background: var(--yx-overlay); z-index: 100;
  transition: left var(--yx-d-slide) var(--yx-ease);
}
.yx-drawer {
  position: absolute; top: 0; right: 0; bottom: 0;
  background: var(--yx-panel); border-left: 1px solid var(--yx-line-2);
  display: flex; flex-direction: column; max-width: 100%;
}
.dhead { padding: 16px 18px; border-bottom: 1px solid var(--yx-line); display: flex; align-items: flex-start; justify-content: space-between; gap: 10px; }
.dhead-main { min-width: 0; }
.dtitle { display: flex; align-items: center; gap: 11px; }
.dav { width: 36px; height: 36px; border-radius: 9px; background: var(--yx-panel-3); display: grid; place-items: center; font-size: 13px; color: var(--yx-text-2); flex: none; }
.dtitle h2 { font-size: var(--yx-fs-drawer); font-weight: var(--yx-fw-medium); margin: 0; color: var(--yx-text); line-height: 1.3; }
.dtitle .sub { font-size: 12px; color: var(--yx-text-3); margin-top: 4px; }
.dbody { flex: 1; overflow: auto; padding: 16px 18px; }
.dfoot { padding: 12px 18px; border-top: 1px solid var(--yx-line); display: flex; gap: 8px; justify-content: flex-end; flex: none; }

.yx-drawer-fade-enter-active, .yx-drawer-fade-leave-active { transition: opacity var(--yx-d-slide) var(--yx-ease); }
.yx-drawer-fade-enter-from, .yx-drawer-fade-leave-to { opacity: 0; }
.yx-drawer-slide-enter-active { transition: transform var(--yx-d-slide) var(--yx-ease); }
.yx-drawer-slide-leave-active { transition: transform var(--yx-d-slide) var(--yx-ease); }
.yx-drawer-slide-enter-from, .yx-drawer-slide-leave-to { transform: translateX(100%); }

@media (prefers-reduced-motion: reduce) {
  .yx-drawer-fade-enter-active, .yx-drawer-fade-leave-active,
  .yx-drawer-slide-enter-active, .yx-drawer-slide-leave-active { transition: none; }
}
</style>
