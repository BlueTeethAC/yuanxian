<template>
  <div>
    <div class="page-head">
      <div>
        <h1>个人中心</h1>
        <p>查看和修改个人资料。</p>
      </div>
    </div>
    <div class="panel" style="padding: 18px; max-width: 520px;">
      <div class="lbl" style="margin-bottom: 10px;">账号</div>
      <div class="kv"><span class="muted">用户名</span><b class="mono">{{ user.name }}</b></div>
      <div class="kv"><span class="muted">用户编号</span><b class="mono">{{ user.userId }}</b></div>
      <div class="kv"><span class="muted">角色</span><b>{{ (user.roles || []).join(' / ') }}</b></div>
    </div>
  </div>
</template>

<script setup>
import useUserStore from '@/store/modules/user'
const user = useUserStore()
</script>

<style scoped>
.kv { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid var(--yx-line); font-size: 13px; }
.kv:last-child { border-bottom: 0; }
.kv b { font-weight: var(--yx-fw-medium); }
</style>
