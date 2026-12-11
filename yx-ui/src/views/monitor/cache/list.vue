<template>
  <div class="yx-cachelist">
    <div class="page-head">
      <div>
        <h1>缓存列表</h1>
        <p>按名称浏览缓存键值，支持单键与整组清理。</p>
      </div>
      <div class="btns">
        <button v-hasPermi="['monitor:cache:list']" class="btn" @click="getList">刷新</button>
        <button v-hasPermi="['monitor:cache:list']" class="btn dangerbtn" @click="handleClearAll">清理全部</button>
      </div>
    </div>

    <div class="layout">
      <!-- 左侧缓存名 -->
      <aside class="panel names">
        <div class="lbl pd">缓存名称</div>
        <div
          v-for="n in cacheNames"
          :key="n.cacheName"
          class="name-item"
          :class="{ on: activeName === n.cacheName }"
          @click="selectName(n.cacheName)"
        >
          <span>{{ n.cacheName }}</span>
          <b class="mono">{{ n.cacheKey }}</b>
        </div>
      </aside>

      <!-- 右侧键列表 -->
      <section class="panel keys">
        <div class="khead">
          <span class="lbl">{{ activeName ? activeName : '选择左侧缓存名称' }}</span>
          <button v-if="activeName" v-hasPermi="['monitor:cache:list']" class="btn sm" @click="handleClearName">清理本组</button>
        </div>
        <div v-loading="loading" class="klist">
          <div v-for="k in cacheKeys" :key="k" class="key-item" @click="openKey(k)">
            <span class="mono">{{ k }}</span>
            <button v-hasPermi="['monitor:cache:list']" class="rbtn danger" title="删除" @click.stop="handleClearKey(k)">
              <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"><path d="M5 7h14M10 7V5h4v2M7 7l1 13h8l1-13"/></svg>
            </button>
          </div>
          <div v-if="!cacheKeys.length && !loading" class="dim center">该分组下暂无缓存键</div>
        </div>
      </section>
    </div>

    <!-- 键值详情抽屉 -->
    <YxDrawer v-model="drawer.open" title="缓存内容" :subtitle="drawer.subtitle" width="480px">
      <pre v-if="cacheValue !== null" class="valbox">{{ cacheValue }}</pre>
      <div v-else class="dim">点击左侧键名查看内容</div>
    </YxDrawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listCacheName, listCacheKey, getCacheValue, clearCacheName, clearCacheKey, clearCacheAll } from '@/api/monitor/cache'
import YxDrawer from '@/components/YxDrawer/index.vue'

defineOptions({ name: 'MonitorCacheList' })

const loading = ref(false)
const cacheNames = ref([])
const cacheKeys = ref([])
const activeName = ref('')
const cacheValue = ref(null)
const drawer = reactive({ open: false, subtitle: '' })

function getList() {
  loading.value = true
  listCacheName().then(res => {
    cacheNames.value = res.data || []
    loading.value = false
  }).catch(() => { loading.value = false })
}

function selectName(name) {
  activeName.value = name
  loading.value = true
  listCacheKey(name).then(res => {
    cacheKeys.value = res.data || []
    loading.value = false
  }).catch(() => { loading.value = false })
}

function openKey(k) {
  getCacheValue(activeName.value, k).then(res => {
    cacheValue.value = res.data
    drawer.subtitle = k
    drawer.open = true
  })
}

function handleClearKey(k) {
  ElMessageBox.confirm(`是否确认删除缓存键「${k}」？`, '删除缓存', {
    confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => clearCacheKey(k)).then(() => {
    ElMessage.success('删除成功')
    if (activeName.value) selectName(activeName.value)
  }).catch(() => {})
}

function handleClearName() {
  ElMessageBox.confirm(`是否确认清理「${activeName.value}」分组下的全部缓存？`, '清理缓存', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => clearCacheName(activeName.value)).then(() => {
    ElMessage.success('清理成功')
    cacheKeys.value = []
  }).catch(() => {})
}

function handleClearAll() {
  ElMessageBox.confirm('是否确认清理全部缓存？该操作会清空整个 Redis 实例。', '清理全部缓存', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => clearCacheAll()).then(() => {
    ElMessage.success('清理成功')
    cacheNames.value = []
    cacheKeys.value = []
    activeName.value = ''
  }).catch(() => {})
}

onMounted(() => {
  getList()
})
</script>

<style scoped lang="scss">
.dangerbtn { color: var(--yx-danger); border-color: var(--yx-danger-line); }
.dangerbtn:hover { background: var(--yx-danger-line); }

.layout { display: grid; grid-template-columns: 280px 1fr; gap: 14px; align-items: start; }
.pd { padding: 12px 14px; border-bottom: 1px solid var(--yx-line); }
.names { overflow: hidden; }
.name-item { display: flex; justify-content: space-between; align-items: center; gap: 10px; padding: 10px 14px; font-size: 12.5px; color: var(--yx-text-2); cursor: pointer; border-bottom: 1px solid var(--yx-line); }
.name-item:last-child { border-bottom: 0; }
.name-item:hover { background: var(--yx-panel-2); color: var(--yx-text); }
.name-item.on { background: var(--yx-panel-2); color: var(--yx-text); box-shadow: inset 2px 0 0 var(--yx-accent); }
.name-item b { font-size: 11px; color: var(--yx-text-3); font-weight: var(--yx-fw-regular); }

.keys { overflow: hidden; }
.khead { display: flex; justify-content: space-between; align-items: center; padding: 12px 14px; border-bottom: 1px solid var(--yx-line); }
.klist { max-height: 560px; overflow: auto; }
.key-item { display: flex; justify-content: space-between; align-items: center; gap: 10px; padding: 9px 14px; font-size: 12px; color: var(--yx-text-2); cursor: pointer; border-bottom: 1px solid var(--yx-line); }
.key-item:hover { background: var(--yx-panel-2); color: var(--yx-text); }
.key-item:last-child { border-bottom:  0; }
.center { text-align: center; padding: 40px 0; font-size: 12px; }

.valbox { margin: 0; padding: 12px 14px; background: var(--yx-bg); border: 1px solid var(--yx-line); border-radius: var(--yx-r-s); font-family: var(--yx-mono); font-size: 12px; line-height: 1.7; color: var(--yx-text-2); white-space: pre-wrap; word-break: break-all; }
</style>
