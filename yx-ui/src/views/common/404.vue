<template>
  <div class="yx-404">
    <div class="lbl mono">404</div>
    <h1>页面不存在</h1>
    <p class="muted">地址有误，或者这个页面还没做。</p>
    <router-link to="/index" class="btn pri">回到首页</router-link>
  </div>
</template>

<style scoped>
.yx-404 { min-height: 100vh; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 8px; }
.yx-404 .lbl { font-size: 13px; color: var(--yx-accent); }
.yx-404 h1 { font-size: 22px; font-weight: var(--yx-fw-medium); margin: 0; }
.yx-404 p { margin: 0 0 14px; font-size: 13px; }
.yx-404 .btn { text-decoration: none; }
</style>
