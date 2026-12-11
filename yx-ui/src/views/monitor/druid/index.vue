<template>
  <div class="yx-druid">
    <div class="page-head">
      <div>
        <h1>数据监控</h1>
        <p>Druid 数据源监控：SQL 执行、慢查询、连接池状态。</p>
      </div>
      <div class="btns">
        <a class="btn" href="/dev-api/druid/index.html" target="_blank" rel="noopener">新窗口打开</a>
      </div>
    </div>
    <div class="panel frame">
      <iframe :src="frameSrc" title="Druid Monitor" />
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

defineOptions({ name: 'MonitorDruid' })

// 走 vite 代理访问后端 druid 监控页
const frameSrc = ref('/dev-api/druid/index.html')
</script>

<style scoped lang="scss">
.frame { height: calc(100vh - 190px); min-height: 500px; overflow: hidden; }
.frame iframe { width: 100%; height: 100%; border: 0; }
</style>
