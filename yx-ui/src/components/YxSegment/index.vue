<template>
  <div class="seg" role="radiogroup">
    <button
      v-for="o in options"
      :key="o.value"
      type="button"
      role="radio"
      :aria-checked="modelValue === o.value"
      :class="{ on: modelValue === o.value }"
      :disabled="disabled"
      @click="emit('update:modelValue', o.value)"
    >{{ o.label }}</button>
  </div>
</template>

<script setup>
/** 分段控件：少量互斥选项。options: [{ label, value }] */
defineProps({
  modelValue: { type: [String, Number, Boolean], default: '' },
  options: { type: Array, default: () => [] },
  disabled: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue'])
</script>

<style scoped lang="scss">
.seg { display: flex; border: 1px solid var(--yx-line-2); border-radius: var(--yx-r-s); overflow: hidden; background: var(--yx-bg); }
.seg button { flex: 1; background: transparent; border: 0; color: var(--yx-text-2); padding: 7px 0; font-size: 12.5px; cursor: pointer; font-family: inherit; transition: background var(--yx-d-hover), color var(--yx-d-hover); }
.seg button + button { border-left: 1px solid var(--yx-line-2); }
.seg button:hover:not(.on):not(:disabled) { color: var(--yx-text); }
.seg button.on { background: var(--yx-panel-3); color: var(--yx-text); }
.seg button:disabled { opacity: 0.5; cursor: not-allowed; }
</style>
