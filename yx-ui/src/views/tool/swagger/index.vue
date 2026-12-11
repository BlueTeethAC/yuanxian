<template>
  <div class="yx-swagger">
    <div class="page-head">
      <div>
        <h1>系统接口</h1>
        <p>springdoc-openapi 接口文档（Swagger UI）。</p>
      </div>
      <div class="btns">
        <a class="btn" href="/dev-api/swagger-ui/index.html" target="_blank" rel="noopener">新窗口打开</a>
      </div>
    </div>
    <div class="panel frame">
      <iframe :src="frameSrc" title="Swagger UI" />
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

defineOptions({ name: 'ToolSwagger' })

// 走 vite 代理访问后端文档
const frameSrc = ref('/dev-api/swagger-ui/index.html')
</script>

<style scoped lang="scss">
.frame { height: calc(100vh - 190px); min-height: 500px; overflow: hidden; }
.frame iframe { width: 100%; height: 100%; border: 0; }
</style>
