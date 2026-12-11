<template>
  <iframe :src="src" class="yx-inner-link" frameborder="0" />
</template>

<script setup>
/** 内链：以 iframe 嵌入 meta.link 指定的地址 */
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const src = computed(() => route.meta.link || '/')
</script>

<style scoped>
.yx-inner-link { display: block; width: 100%; height: calc(100vh - var(--yx-topbar-h) - 62px); border: 0; }
</style>
