<template>
  <div class="yx-joblog">
    <div class="page-head">
      <div>
        <h1>任务日志</h1>
        <p>定时任务执行记录。</p>
      </div>
      <div class="btns">
        <button class="btn" @click="$router.push('/monitor/job')">返回任务</button>
        <button v-hasPermi="['monitor:job:export']" class="btn" @click="handleExport">导出</button>
        <button v-hasPermi="['monitor:job:remove']" class="btn" @click="handleClean">清空日志</button>
      </div>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <div class="search">
        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>
        <input v-model="queryParams.jobName" placeholder="任务名称" @keyup.enter="handleQuery" />
      </div>
      <button v-for="s in statusChips" :key="s.value" class="chip" :class="{ on: queryParams.status === s.value }" @click="setStatus(s.value)">{{ s.label }}</button>
      <div class="daterange">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          range-separator="-"
          start-placeholder="执行时间"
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
      <el-table v-loading="loading" :data="logList" row-key="jobLogId">
        <el-table-column label="任务名称" min-width="180" prop="jobName" />
        <el-table-column label="任务组" width="110" prop="jobGroup" />
        <el-table-column label="调用目标" min-width="200">
          <template #default="{ row }"><span class="mono small">{{ row.invokeTarget }}</span></template>
        </el-table-column>
        <el-table-column label="结果" width="90">
          <template #default="{ row }"><span class="st" :class="row.status === '0' ? 'ok' : 'danger'">{{ row.status === '0' ? '成功' : '失败' }}</span></template>
        </el-table-column>
        <el-table-column label="执行时间" width="160">
          <template #default="{ row }"><span class="mono small">{{ parseTime(row.createTime) }}</span></template>
        </el-table-column>
        <el-table-column label="" width="40" align="right">
          <template #default="{ row }">
            <span class="rowact" @click.stop>
              <button v-hasPermi="['monitor:job:remove']" class="rbtn danger" title="删除" @click="handleDelete(row)">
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
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listJobLog, delJobLog, cleanJobLog } from '@/api/monitor/job'
import { download } from '@/utils/request'
import { addDateRange, parseTime } from '@/utils/yx'

defineOptions({ name: 'MonitorJobLog' })

const loading = ref(false)
const logList = ref([])
const total = ref(0)
const dateRange = ref([])

const queryParams = reactive({ pageNum: 1, pageSize: 20, jobName: '', status: '' })

const statusChips = [{ label: '全部结果', value: '' }, { label: '成功', value: '0' }, { label: '失败', value: '1' }]
const hasFilter = computed(() => !!(queryParams.jobName || queryParams.status || dateRange.value.length))
const rangeText = computed(() => { if (!total.value) return '0 条'; const s = (queryParams.pageNum - 1) * queryParams.pageSize + 1; return `${s}–${Math.min(queryParams.pageNum * queryParams.pageSize, total.value)} / ${total.value}` })

function getList() {
  loading.value = true
  listJobLog(addDateRange(queryParams, dateRange.value)).then(res => {
    logList.value = res.rows
    total.value = res.total
    loading.value = false
  }).catch(() => { loading.value = false })
}

function setStatus(v) { queryParams.status = v; handleQuery() }
function handleQuery() { queryParams.pageNum = 1; getList() }
function resetQuery() {
  queryParams.jobName = ''
  queryParams.status = ''
  dateRange.value = []
  handleQuery()
}

function handleDelete(row) {
  ElMessageBox.confirm('是否确认删除该任务日志？', '删除日志', {
    confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => delJobLog(row.jobLogId)).then(() => {
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}

function handleClean() {
  ElMessageBox.confirm('是否确认清空所有任务日志？', '清空日志', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => cleanJobLog()).then(() => {
    ElMessage.success('清空成功')
    getList()
  }).catch(() => {})
}

function handleExport() {
  download('monitor/jobLog/export', { ...queryParams }, `joblog_${new Date().getTime()}.xlsx`)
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
}
.hint { font-family: var(--yx-mono); font-size: 11px; color: var(--yx-text-3); margin-left: 6px; }

.foot { display: flex; justify-content: space-between; align-items: center; padding: 10px 14px; font-size: 11px; color: var(--yx-text-3); border-top: 1px solid var(--yx-line); }
.pg { justify-content: flex-end; }

.small { font-size: 11.5px; }

.rowact { opacity: 0; transition: opacity var(--yx-d-hover); display: inline-flex; }
:deep(.el-table__row:hover) .rowact { opacity: 1; }
</style>
