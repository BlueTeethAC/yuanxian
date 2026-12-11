<template>
  <div class="yx-server">
    <div class="page-head">
      <div>
        <h1>服务监控</h1>
        <p>服务器与 JVM 运行状态，每 10 秒自动刷新。</p>
      </div>
      <div class="btns">
        <button class="btn" @click="getList">立即刷新</button>
      </div>
    </div>

    <div v-loading="loading" class="grid">
      <!-- CPU -->
      <div class="panel block">
        <div class="bhead"><span class="lbl">CPU</span><span class="mono dim">{{ server.cpu?.cpuNum }} 核</span></div>
        <div class="meter"><div class="meter-bar" :style="{ width: pct(server.cpu?.used) }" /></div>
        <div class="kvs">
          <div class="kv"><span>系统占用</span><b class="mono">{{ server.cpu?.sys }}%</b></div>
          <div class="kv"><span>用户占用</span><b class="mono">{{ server.cpu?.used }}%</b></div>
          <div class="kv"><span>当前空闲</span><b class="mono">{{ server.cpu?.free }}%</b></div>
        </div>
      </div>

      <!-- 内存 -->
      <div class="panel block">
        <div class="bhead"><span class="lbl">内存</span><span class="mono dim">{{ server.mem?.total }} GB</span></div>
        <div class="meter"><div class="meter-bar" :style="{ width: pct(server.mem?.usage) }" /></div>
        <div class="kvs">
          <div class="kv"><span>已用</span><b class="mono">{{ server.mem?.used }} GB · {{ server.mem?.usage }}%</b></div>
          <div class="kv"><span>空闲</span><b class="mono">{{ server.mem?.free }} GB</b></div>
        </div>
      </div>

      <!-- JVM -->
      <div class="panel block">
        <div class="bhead"><span class="lbl">JVM</span><span class="mono dim">Java {{ server.jvm?.version }}</span></div>
        <div class="meter"><div class="meter-bar jvm" :style="{ width: pct(server.jvm?.usage) }" /></div>
        <div class="kvs">
          <div class="kv"><span>已用</span><b class="mono">{{ server.jvm?.used }} MB · {{ server.jvm?.usage }}%</b></div>
          <div class="kv"><span>空闲</span><b class="mono">{{ server.jvm?.free }} MB</b></div>
          <div class="kv"><span>运行时长</span><b>{{ server.jvm?.runTime }}</b></div>
        </div>
      </div>

      <!-- 服务器信息 -->
      <div class="panel block span2">
        <div class="bhead"><span class="lbl">服务器信息</span></div>
        <div class="info-grid">
          <div class="kv"><span>操作系统</span><b>{{ server.sys?.osName }}</b></div>
          <div class="kv"><span>系统架构</span><b class="mono">{{ server.sys?.osArch }}</b></div>
          <div class="kv"><span>服务器名称</span><b>{{ server.sys?.computerName }}</b></div>
          <div class="kv"><span>服务器 IP</span><b class="mono">{{ server.sys?.computerIp }}</b></div>
          <div class="kv"><span>系统运行时长</span><b>{{ server.sys?.osStartTime }}</b></div>
          <div class="kv"><span>Java 版本</span><b class="mono">{{ server.jvm?.version }}</b></div>
          <div class="kv"><span>JVM 路径</span><b class="mono small">{{ server.jvm?.home }}</b></div>
          <div class="kv"><span>JVM 名称</span><b>{{ server.jvm?.name }}</b></div>
          <div class="kv"><span>JVM 最大可用</span><b class="mono">{{ server.jvm?.max }} MB</b></div>
          <div class="kv"><span>JVM 已分配</span><b class="mono">{{ server.jvm?.total }} MB</b></div>
        </div>
      </div>

      <!-- 磁盘状态 -->
      <div class="panel block span2">
        <div class="bhead"><span class="lbl">磁盘状态</span></div>
        <el-table :data="server.sysFiles || []" size="small">
          <el-table-column label="盘符" prop="dirName" width="100" />
          <el-table-column label="文件系统" prop="sysTypeName" min-width="120" />
          <el-table-column label="总大小" prop="total" width="110" />
          <el-table-column label="可用大小" prop="free" width="110" />
          <el-table-column label="已用大小" prop="used" width="110" />
          <el-table-column label="使用率" width="140">
            <template #default="{ row }">
              <div class="diskbar"><div class="meter mini"><div class="meter-bar" :style="{ width: row.usedPercent }" /></div><span class="mono small">{{ row.usedPercent }}</span></div>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { getServer } from '@/api/monitor/server'

defineOptions({ name: 'MonitorServer' })

const loading = ref(false)
const server = ref({})
let timer = null

const pct = v => (v === undefined || v === null ? '0%' : Math.min(100, Number(v)).toFixed(0) + '%')

function getList() {
  loading.value = true
  getServer().then(res => {
    server.value = res.data || {}
    loading.value = false
  }).catch(() => { loading.value = false })
}

onMounted(() => {
  getList()
  timer = setInterval(getList, 10000)
})
onBeforeUnmount(() => { if (timer) clearInterval(timer) })
</script>

<style scoped lang="scss">
.grid { display: grid; grid-template-columns: 1fr 1fr; gap: 14px; }
.block { padding: 16px 18px; }
.span2 { grid-column: span 2; }
.bhead { display: flex; justify-content: space-between; align-items: center; margin-bottom: 14px; }

.meter { height: 6px; border-radius: 3px; background: var(--yx-panel-3); overflow: hidden; margin-bottom: 14px; }
.meter-bar { height: 100%; border-radius: 3px; background: var(--yx-accent); transition: width 0.4s ease; }
.meter-bar.jvm { background: var(--yx-ok); }
.meter.mini { width: 90px; margin: 0; flex: none; }

.kvs { display: grid; grid-template-columns: repeat(2, 1fr); gap: 6px 24px; }
.kv { display: flex; justify-content: space-between; font-size: 12.5px; }
.kv span { color: var(--yx-text-3); }
.kv b { font-weight: var(--yx-fw-regular); color: var(--yx-text); text-align: right; }

.info-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 8px 40px; }
.small { font-size: 11.5px; }
.diskbar { display: flex; align-items: center; gap: 10px; }
</style>
