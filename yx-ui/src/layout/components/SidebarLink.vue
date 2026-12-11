<template>
  <a v-if="external" :href="item.meta.link" target="_blank" rel="noopener" class="item" :class="{ sub }" :title="item.meta.title">
    <el-icon><component :is="icon" /></el-icon>
    <span class="t">{{ item.meta.title }}</span>
  </a>
  <router-link v-else :to="item.path" class="item" :class="{ on: active, sub }" :title="item.meta.title">
    <el-icon><component :is="icon" /></el-icon>
    <span class="t">{{ item.meta.title }}</span>
  </router-link>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { isExternal } from '@/utils/yx'

const props = defineProps({
  item: { type: Object, required: true },
  /** 子菜单下的页面（缩进显示） */
  sub: { type: Boolean, default: false }
})

const route = useRoute()
const external = computed(() => !!props.item.meta?.link && isExternal(props.item.meta.link))
const icon = computed(() => props.item.meta?.icon || 'Document')
const active = computed(() => {
  const p = props.item.path
  return route.path === p || route.path.startsWith(p + '/')
})
</script>
