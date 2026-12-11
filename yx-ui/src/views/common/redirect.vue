<template>
  <div />
</template>

<script setup>
/** 中转页：/redirect/p?xxx → 目标页，用于刷新当前页 */
import { useRoute, useRouter } from 'vue-router'
const route = useRoute()
const router = useRouter()
router.replace({ path: '/' + (route.params.path || ''), query: route.query })
</script>
