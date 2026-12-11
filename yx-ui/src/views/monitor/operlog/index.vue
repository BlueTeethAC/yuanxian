<template>
  <div class="yx-operlog">
    <div class="page-head">
      <div>
        <h1>操作日志</h1>
        <p>系统操作审计记录。点击行在右侧查看详情。</p>
      </div>
      <div class="btns">
        <button v-hasPermi="['monitor:operlog:remove']" class="btn" @click="handleClean">清空日志</button>
        <button v-hasPermi="['monitor:operlog:export']" class="btn" @click="handleExport">导出</button>
      </div>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <div class="search">
        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>
        <input v-model="queryParams.title" placeholder="系统模块" @keyup.enter="handleQuery" />
        <span class="sep" />
        <input v-model="queryParams.operName" placeholder="操作人员" @keyup.enter="handleQuery" />
      </div>
      <button v-for="s in typeChips" :key="s.value" class="chip" :class="{ on: queryParams.businessType === s.value }" @click="setType(s.value)">{{ s.label }}</button>
      <button v-for="s in statusChips" :key="s.value" class="chip" :class="{ on: queryParams.status === s.value }" @click="setStatus(s.value)">{{ s.label }}</button>
      <div class="daterange">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          range-separator="-"
          start-placeholder="操作时间"
          end-placeholder="结束"
          unlink-panels
          @change="handleQuery"
        />
      </div>
      <button v-if="hasFilter" class="chip" @click="resetQuery">清除筛选</button>
      <span class="hint">{{ total }} 条</span>
    </div>

    <!-- 列表 -->
    <div class="panel">
      <el-table v-loading="loading" :data="operlogList" row-key="operId" highlight-current-row @row-click="openRow">
        <el-table-column label="操作模块" min-width="180">
          <template #default="{ row }">
            <div class="mod">
              <b>{{ row.title }}</b>
              <small>{{ operTypeText(row.businessType) }}</small>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作人员" width="120" prop="operName">
          <template #default="{ row }">{{ row.operName || '-' }}</template>
        </el-table-column>
        <el-table-column label="主机" min-width="140">
          <template #default="{ row }"><span class="mono small">{{ row.operIp }}</span></template>
        </el-table-column>
        <el-table-column label="结果" width="90">
          <template #default="{ row }"><span class="st" :class="row.status === 0 ? 'ok' : 'danger'">{{ row.status === 0 ? '成功' : '失败' }}</span></template>
        </el-table-column>
        <el-table-column label="操作时间" width="160">
          <template #default="{ row }"><span class="mono small">{{ parseTime(row.operTime) }}</span></template>
        </el-table-column>
        <el-table-column label="" width="40" align="right">
          <template #default="{ row }">
            <span class="rowact" @click.stop>
              <button v-hasPermi="['monitor:operlog:remove']" class="rbtn danger" title="删除" @click="handleDelete(row)">
                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"><path d="M5 7h14M10 7V5h4v2M7 7l1 13h8l1-13"/></svg>
              </button>
            </span>
          </template>
        </el-table-column>
      </el-table>
      <div class="foot">
        <span class="mono">{{ rangeText }}</span>
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          class="pg"
          background
          layout="prev, pager, next, sizes, total"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          @size-change="getList"
          @current-change="getList"
        />
      </div>
    </div>

    <!-- 详情抽屉 -->
    <YxDrawer v-model="drawer.open" title="操作详情" :subtitle="drawer.subtitle" initial="志" width="480px">
      <div v-if="current" class="detail">
        <div class="kv"><span>操作模块</span><b>{{ current.title }}</b></div>
        <div class="kv"><span>操作类型</span><b>{{ operTypeText(current.businessType) }}</b></div>
        <div class="kv"><span>操作人员</span><b>{{ current.operName || '-' }}</b></div>
        <div class="kv"><span>请求地址</span><b class="mono small">{{ current.operUrl }}</b></div>
        <div class="kv"><span>请求方式</span><b class="mono">{{ current.requestMethod }}</b></div>
        <div class="kv"><span>操作方法</span><b class="mono small">{{ current.method }}</b></div>
        <div class="kv"><span>操作 IP</span><b class="mono">{{ current.operIp }}</b></div>
        <div class="kv"><span>操作地点</span><b>{{ current.operLocation || '-' }}</b></div>
        <div class="kv"><span>操作时间</span><b class="mono">{{ parseTime(current.operTime) }}</b></div>
        <div class="kv"><span>结果</span><b><span class="st" :class="current.status === 0 ? 'ok' : 'danger'">{{ current.status === 0 ? '成功' : '失败' }}</span></b></div>
        <div v-if="current.errorMsg" class="kv col"><span>错误消息</span><pre class="errbox">{{ current.errorMsg }}</pre></div>
        <div v-if="current.operParam" class="kv col"><span>请求参数</span><pre class="reqbox">{{ pretty(current.operParam) }}</pre></div>
        <div v-if="current.jsonResult" class="kv col"><span>返回结果</span><pre class="reqbox">{{ pretty(current.jsonResult) }}</pre></div>
      </div>
    </YxDrawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listOperlog, delOperlog, cleanOperlog } from '@/api/monitor/operlog'
import { useDict } from '@/store/modules/dict'
import { download } from '@/utils/request'
import { addDateRange, parseTime } from '@/utils/yx'
import YxDrawer from '@/components/YxDrawer/index.vue'

defineOptions({ name: 'MonitorOperlog' })

const { yx_oper_type } = useDict('yx_oper_type')

const loading = ref(false)
const operlogList = ref([])
const total = ref(0)
const dateRange = ref([])
const current = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 20, title: '', operName: '', businessType: '', status: '' })

const drawer = reactive({ open: false, subtitle: '' })

const typeChips = computed(() => [{ label: '全部类型', value: '' }, ...(yx_oper_type.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue }))])
const operTypeText = t => (yx_oper_type.value || []).find(d => d.dictValue === String(t))?.dictLabel || t
const statusChips = [{ label: '全部结果', value: '' }, { label: '成功', value: '0' }, { label: '失败', value: '1' }]
const hasFilter = computed(() => !!(queryParams.title || queryParams.operName || queryParams.businessType || queryParams.status || dateRange.value.length))

const rangeText = computed(() => { if (!total.value) return '0 条'; const s = (queryParams.pageNum - 1) * queryParams.pageSize + 1; return `${s}–${Math.min(queryParams.pageNum * queryParams.pageSize, total.value)} / ${total.value}` })

function getList() {
  loading.value = true
  listOperlog(addDateRange(queryParams, dateRange.value)).then(res => {
    operlogList.value = res.rows
    total.value = res.total
    loading.value = false
  }).catch(() => { loading.value = false })
}

function setType(v) { queryParams.businessType = v; handleQuery() }
function setStatus(v) { queryParams.status = v; handleQuery() }
function handleQuery() { queryParams.pageNum = 1; getList() }
function resetQuery() {
  queryParams.title = ''
  queryParams.operName = ''
  queryParams.businessType = ''
  queryParams.status = ''
  dateRange.value = []
  handleQuery()
}

function openRow(row) {
  current.value = row
  drawer.subtitle = `${row.title} · ${parseTime(row.operTime)}`
  drawer.open = true
}

function pretty(str) {
  try { return JSON.stringify(JSON.parse(str), null, 2) } catch (e) { return str }
}

function handleDelete(row) {
  ElMessageBox.confirm(`是否确认删除该操作日志？`, '删除日志', {
    confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => delOperlog(row.operId)).then(() => {
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}

function handleClean() {
  ElMessageBox.confirm('是否确认清空所有操作日志？', '清空日志', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => cleanOperlog()).then(() => {
    ElMessage.success('清空成功')
    getList()
  }).catch(() => {})
}

function handleExport() {
  download('monitor/operlog/export', { ...queryParams }, `operlog_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList()
})
</script>

<style scoped lang="scss">
.filters { display: flex; align-items: center; gap: 6px; margin-bottom: 12px; flex-wrap: wrap; }
.search {
  display: flex; align-items: center; gap: 8px; border: 1px solid var(--yx-line-2); border-radius: var(--yx-r-s);
  padding: 0 10px; height: 32px; width: 300px; background: var(--yx-bg); color: var(--yx-text-3); transition: box-shadow var(--yx-d-hover);
  &:focus-within { box-shadow: 0 0 0 2px var(--yx-accent) inset; }
  svg { flex: none; }
  input { flex: 1; min-width: 0; border: 0; background: transparent; color: var(--yx-text); font-size: 12.5px; font-family: inherit; outline: none; }
  input::placeholder { color: var(--yx-text-3); }
  .sep { width: 1px; height: 14px; background: var(--yx-line-2); flex: none; }
}
.hint { font-family: var(--yx-mono); font-size: 11px; color: var(--yx-text-3); margin-left: 6px; }

.foot { display: flex; justify-content: space-between; align-items: center; padding: 10px 14px; font-size: 11px; color: var(--yx-text-3); border-top: 1px solid var(--yx-line); }
.pg { justify-content: flex-end; }

.mod b { display: block; font-weight: var(--yx-fw-medium); font-size: 13px; color: var(--yx-text); line-height: 1.3; }
.mod small { font-size: 11px; color: var(--yx-text-3); }
.small { font-size: 11.5px; }

.rowact { opacity: 0; transition: opacity var(--yx-d-hover); display: inline-flex; }
:deep(.el-table__row:hover) .rowact,
:deep(.el-table__row.current-row) .rowact { opacity: 1; }
:deep(.el-table__row) { cursor: pointer; }
:deep(.el-table__row.current-row) > td:first-child { box-shadow: inset 2px 0 0 var(--yx-accent); }
:deep(.el-table__body tr.current-row > td.el-table__cell) { background: var(--yx-panel-2); }

.detail { display: flex; flex-direction: column; gap: 2px; }
.kv { display: flex; justify-content: space-between; align-items: baseline; gap: 16px; padding: 8px 0; border-bottom: 1px solid var(--yx-line); }
.kv span { font-size: 12px; color: var(--yx-text-3); flex: none; }
.kv b { font-weight: var(--yx-fw-regular); font-size: 12.5px; color: var(--yx-text); text-align: right; word-break: break-all; }
.kv.col { flex-direction: column; gap: 6px; }
.kv.col b { text-align: left; width: 100%; }
.errbox, .reqbox { margin: 0; padding: 10px 12px; background: var(--yx-bg); border: 1px solid var(--yx-line); border-radius: var(--yx-r-s); font-family: var(--yx-mono); font-size: 11.5px; line-height: 1.6; color: var(--yx-text-2); white-space: pre-wrap; word-break: break-all; max-height: 200px; overflow: auto; }
.errbox { color: var(--yx-danger); }
</style>
