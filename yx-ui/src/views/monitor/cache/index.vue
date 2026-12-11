<template>
  <div class="yx-cache">
    <div class="page-head">
      <div>
        <h1>缓存监控</h1>
        <p>Redis 运行信息与命令统计，依赖缓存监控权限。</p>
      </div>
      <div class="btns">
        <button v-hasPermi="['monitor:cache:list']" class="btn" @click="getList">刷新</button>
      </div>
    </div>

    <div v-loading="loading">
      <!-- 指标卡 -->
      <div class="metrics">
        <div class="metric"><span class="lbl">Redis 版本</span><b class="mono">{{ info.redis_version || '-' }}</b><span>运行模式 {{ info.redis_mode || '-' }}</span></div>
        <div class="metric"><span class="lbl">运行时长</span><b class="mono">{{ info.uptime_in_days || 0 }} 天</b><span>{{ info.uptime_in_seconds || 0 }} 秒</span></div>
        <div class="metric"><span class="lbl">连接数</span><b class="mono">{{ info.connected_clients || 0 }}</b><span>阻塞 {{ info.blocked_clients || 0 }}</span></div>
        <div class="metric"><span class="lbl">内存占用</span><b class="mono">{{ info.used_memory_human || '-' }}</b><span>峰值 {{ info.used_memory_peak_human || '-' }}</span></div>
        <div class="metric"><span class="lbl">命令处理数</span><b class="mono">{{ info.total_commands_processed || 0 }}</b><span>每秒 {{ info.instantaneous_ops_per_sec || 0 }}</span></div>
        <div class="metric"><span class="lbl">Key 数量</span><b class="mono">{{ cache.dbSize || 0 }}</b><span>命中率 {{ hitRate }}</span></div>
      </div>

      <!-- 命令统计 -->
      <div class="panel block">
        <div class="bhead"><span class="lbl">命令统计</span></div>
        <div class="cmdlist">
          <div v-for="c in cache.commandStats || []" :key="c.name" class="cmdrow">
            <span class="mono">{{ c.name }}</span>
            <div class="bar"><div class="bar-fill" :style="{ width: cmdPct(c.value) }" /></div>
            <b class="mono">{{ c.value }}</b>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getCache } from '@/api/monitor/cache'

defineOptions({ name: 'MonitorCache' })

const loading = ref(false)
const cache = ref({})
const info = ref({})

const hitRate = computed(() => {
  const hit = Number(info.value.keyspace_hits || 0)
  const miss = Number(info.value.keyspace_misses || 0)
  if (!hit && !miss) return '-'
  return ((hit / (hit + miss)) * 100).toFixed(1) + '%'
})

const maxCmd = computed(() => Math.max(1, ...(cache.value.commandStats || []).map(c => Number(c.value) || 0)))

function cmdPct(v) {
  return ((Number(v) || 0) / maxCmd.value * 100).toFixed(0) + '%'
}

function getList() {
  loading.value = true
  getCache().then(res => {
    cache.value = res.data || {}
    info.value = cache.value.info || {}
    loading.value = false
  }).catch(() => { loading.value = false })
}

onMounted(() => {
  getList()
})
</script>

<style scoped lang="scss">
.metrics { display: grid; grid-template-columns: repeat(6, 1fr); gap: 12px; margin-bottom: 14px; }
.block { padding: 16px 18px; margin-top: 14px; }
.bhead { margin-bottom: 14px; }

.cmdlist { display: grid; grid-template-columns: 1fr 1fr; gap: 8px 32px; }
.cmdrow { display: flex; align-items: center; gap: 12px; font-size: 12.5px; }
.cmdrow > span { width: 80px; color: var(--yx-text-2); flex: none; }
.cmdrow b { width: 44px; text-align: right; color: var(--yx-text); flex: none; font-weight: var(--yx-fw-regular); }
.bar { flex: 1; height: 4px; border-radius: 2px; background: var(--yx-panel-3); overflow: hidden; }
.bar-fill { height: 100%; background: var(--yx-accent); border-radius: 2px; }
</style>
