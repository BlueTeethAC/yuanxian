<template>
  <div class="yx-gen">
    <div class="page-head">
      <div>
        <h1>代码生成</h1>
        <p>导入数据表后生成前后端代码。点击行在右侧配置字段。</p>
      </div>
      <div class="btns">
        <button v-hasPermi="['tool:gen:import']" class="btn" @click="openImport">导入表</button>
      </div>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <div class="search">
        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>
        <input v-model="queryParams.tableName" class="mono" placeholder="表名称" @keyup.enter="handleQuery" />
        <span class="sep" />
        <input v-model="queryParams.tableComment" placeholder="表描述" @keyup.enter="handleQuery" />
      </div>
      <div class="daterange">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          range-separator="-"
          start-placeholder="创建时间"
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
      <el-table v-loading="loading" :data="tableList" row-key="tableId" highlight-current-row @row-click="openRow">
        <el-table-column label="数据表" min-width="220">
          <template #default="{ row }">
            <div class="mod">
              <b>{{ row.tableName }}</b>
              <small>{{ row.tableComment || '-' }}</small>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="实体类" min-width="160">
          <template #default="{ row }"><span class="mono small">{{ row.className }}</span></template>
        </el-table-column>
        <el-table-column label="功能名" min-width="130">
          <template #default="{ row }"><span class="small">{{ row.functionName }}</span></template>
        </el-table-column>
        <el-table-column label="创建时间" width="120">
          <template #default="{ row }"><span class="mono small">{{ parseTime(row.createTime, '{y}-{m}-{d}') }}</span></template>
        </el-table-column>
        <el-table-column label="" width="130" align="right">
          <template #default="{ row }">
            <span class="rowact" @click.stop>
              <button v-hasPermi="['tool:gen:preview']" class="rbtn" title="预览" @click="handlePreview(row)">
                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M1 12s4-7 11-7 11 7 11 7-4 7-11 7-11-7-11-7z"/><circle cx="12" cy="12" r="3"/></svg>
              </button>
              <button v-hasPermi="['tool:gen:code']" class="rbtn" title="生成代码" @click="handleGen(row)">
                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4M7 10l5 5 5-5M12 15V3"/></svg>
              </button>
              <button v-hasPermi="['tool:gen:remove']" class="rbtn danger" title="删除" @click="handleDelete(row)">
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

    <!-- 导入表抽屉 -->
    <YxDrawer v-model="importDrawer.open" title="导入表" subtitle="选择要生成代码的数据表" initial="表" width="520px">
      <div class="importbar">
        <el-input v-model="importQuery.tableName" class="mono" placeholder="表名称" clearable @keyup.enter="getDbList" />
        <el-input v-model="importQuery.tableComment" placeholder="表描述" clearable @keyup.enter="getDbList" />
        <button class="btn" @click="getDbList">搜索</button>
      </div>
      <el-table v-loading="importLoading" :data="dbTableList" row-key="tableName" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="40" />
        <el-table-column label="表名称" prop="tableName" min-width="200" />
        <el-table-column label="表描述" prop="tableComment" min-width="180" />
        <el-table-column label="创建时间" width="120">
          <template #default="{ row }"><span class="mono small">{{ parseTime(row.createTime, '{y}-{m}-{d}') }}</span></template>
        </el-table-column>
      </el-table>
      <template #footer>
        <button class="btn" @click="importDrawer.open = false">取消</button>
        <button v-hasPermi="['tool:gen:import']" class="btn pri" :disabled="!selectedTables.length" @click="handleImport">导入 {{ selectedTables.length ? `（${selectedTables.length}）` : '' }}</button>
      </template>
    </YxDrawer>

    <!-- 预览抽屉 -->
    <YxDrawer v-model="previewDrawer.open" title="预览代码" :subtitle="previewDrawer.subtitle" width="720px">
      <div v-if="previewData" class="preview">
        <div class="tabs">
          <button v-for="(v, k) in previewData" :key="k" class="tab" :class="{ on: activeTab === k }" @click="activeTab = k">{{ k }}</button>
        </div>
        <pre class="codebox">{{ previewData[activeTab] }}</pre>
      </div>
    </YxDrawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listTable, listDbTable, importTable, delTable, previewTable, genCode } from '@/api/tool/gen'
import { download } from '@/utils/request'
import { addDateRange, parseTime } from '@/utils/yx'
import YxDrawer from '@/components/YxDrawer/index.vue'

defineOptions({ name: 'ToolGen' })

const loading = ref(false)
const tableList = ref([])
const total = ref(0)
const dateRange = ref([])

const queryParams = reactive({ pageNum: 1, pageSize: 20, tableName: '', tableComment: '' })

const importDrawer = reactive({ open: false })
const importLoading = ref(false)
const dbTableList = ref([])
const selectedTables = ref([])
const importQuery = reactive({ tableName: '', tableComment: '' })

const previewDrawer = reactive({ open: false, subtitle: '' })
const previewData = ref(null)
const activeTab = ref('')

const hasFilter = computed(() => !!(queryParams.tableName || queryParams.tableComment || dateRange.value.length))
const rangeText = computed(() => { if (!total.value) return '0 条'; const s = (queryParams.pageNum - 1) * queryParams.pageSize + 1; return `${s}–${Math.min(queryParams.pageNum * queryParams.pageSize, total.value)} / ${total.value}` })

function getList() {
  loading.value = true
  listTable(addDateRange(queryParams, dateRange.value)).then(res => {
    tableList.value = res.rows
    total.value = res.total
    loading.value = false
  }).catch(() => { loading.value = false })
}

function handleQuery() { queryParams.pageNum = 1; getList() }
function resetQuery() {
  queryParams.tableName = ''
  queryParams.tableComment = ''
  dateRange.value = []
  handleQuery()
}

function openRow(row) {
  // 行点击进入编辑配置，当前先提供预览
  handlePreview(row)
}

function openImport() {
  importDrawer.open = true
  getDbList()
}

function getDbList() {
  importLoading.value = true
  listDbTable(importQuery).then(res => {
    dbTableList.value = res.rows || []
    importLoading.value = false
  }).catch(() => { importLoading.value = false })
}

function handleSelectionChange(rows) {
  selectedTables.value = rows
}

function handleImport() {
  if (!selectedTables.value.length) return
  importTable(selectedTables.value.map(t => t.tableName)).then(() => {
    ElMessage.success('导入成功')
    importDrawer.open = false
    getList()
  })
}

function handlePreview(row) {
  previewTable(row.tableId).then(res => {
    previewData.value = res.data
    const keys = Object.keys(res.data || {})
    activeTab.value = keys[0] || ''
    previewDrawer.subtitle = `${row.tableName} · ${keys.length} 个文件`
    previewDrawer.open = true
  })
}

function handleGen(row) {
  ElMessageBox.confirm(`是否确认生成「${row.tableName}」的代码？将下载压缩包。`, '生成代码', {
    confirmButtonText: '确定', cancelButtonText: '取消'
  }).then(() => download('tool/gen/batchGenCode', { tables: row.tableName, fileName: row.tableName + '.zip' }, row.tableName + '.zip')).catch(() => {})
}

function handleDelete(row) {
  ElMessageBox.confirm(`是否确认删除「${row.tableName}」的生成配置？`, '删除', {
    confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => delTable([row.tableId])).then(() => {
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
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

.importbar { display: flex; gap: 10px; margin-bottom: 12px; }

.preview { display: flex; flex-direction: column; height: 100%; }
.tabs { display: flex; gap: 4px; flex-wrap: wrap; margin-bottom: 10px; }
.tab { border: 1px solid var(--yx-line); background: transparent; color: var(--yx-text-2); font-size: 11.5px; font-family: var(--yx-mono); padding: 4px 10px; border-radius: 6px; cursor: pointer; }
.tab.on { background: var(--yx-panel-3); color: var(--yx-text); border-color: var(--yx-line-2); }
.codebox { flex: 1; margin: 0; padding: 14px; background: var(--yx-bg); border: 1px solid var(--yx-line); border-radius: var(--yx-r-s); font-family: var(--yx-mono); font-size: 11.5px; line-height: 1.7; color: var(--yx-text-2); white-space: pre; overflow: auto; max-height: 560px; }
</style>
