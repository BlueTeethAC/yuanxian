<template>
  <div class="yx-logininfor">
    <div class="page-head">
      <div>
        <h1>登录日志</h1>
        <p>登录与登出记录，可解锁被锁定的账户。</p>
      </div>
      <div class="btns">
        <button v-hasPermi="['monitor:logininfor:remove']" class="btn" @click="handleClean">清空日志</button>
        <button v-hasPermi="['monitor:logininfor:export']" class="btn" @click="handleExport">导出</button>
      </div>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <div class="search">
        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>
        <input v-model="queryParams.userName" placeholder="登录账号" @keyup.enter="handleQuery" />
        <span class="sep" />
        <input v-model="queryParams.ipaddr" class="mono" placeholder="IP 地址" @keyup.enter="handleQuery" />
      </div>
      <button v-for="s in statusChips" :key="s.value" class="chip" :class="{ on: queryParams.status === s.value }" @click="setStatus(s.value)">{{ s.label }}</button>
      <div class="daterange">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          range-separator="-"
          start-placeholder="登录时间"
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
      <el-table v-loading="loading" :data="logininforList" row-key="infoId">
        <el-table-column label="登录账号" min-width="140">
          <template #default="{ row }">
            <div class="mod">
              <b>{{ row.userName }}</b>
              <small>{{ row.browser || '-' }}</small>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="主机" width="140">
          <template #default="{ row }"><span class="mono small">{{ row.ipaddr }}</span></template>
        </el-table-column>
        <el-table-column label="登录地点" min-width="140">
          <template #default="{ row }"><span class="small">{{ row.loginLocation || '-' }}</span></template>
        </el-table-column>
        <el-table-column label="结果" width="110">
          <template #default="{ row }">
            <div class="rescell">
              <span class="st" :class="row.status === '0' ? 'ok' : 'danger'">{{ row.status === '0' ? '成功' : '失败' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="消息" min-width="160" :show-overflow-tooltip="true">
          <template #default="{ row }"><span class="small muted">{{ row.msg }}</span></template>
        </el-table-column>
        <el-table-column label="登录时间" width="160">
          <template #default="{ row }"><span class="mono small">{{ parseTime(row.loginTime) }}</span></template>
        </el-table-column>
        <el-table-column label="" width="76" align="right">
          <template #default="{ row }">
            <span class="rowact" @click.stop>
              <button v-if="row.status === '1'" v-hasPermi="['monitor:logininfor:unlock']" class="rbtn" title="解锁账户" @click="handleUnlock(row)">
                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><rect x="5" y="10" width="14" height="10" rx="2"/><path d="M8 10V7a4 4 0 0 1 8 0v3"/></svg>
              </button>
              <button v-hasPermi="['monitor:logininfor:remove']" class="rbtn danger" title="删除" @click="handleDelete(row)">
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
import { listLogininfor, delLogininfor, unlockLogininfor, cleanLogininfor } from '@/api/monitor/operlog'
import { download } from '@/utils/request'
import { addDateRange, parseTime } from '@/utils/yx'

defineOptions({ name: 'MonitorLogininfor' })

const loading = ref(false)
const logininforList = ref([])
const total = ref(0)
const dateRange = ref([])

const queryParams = reactive({ pageNum: 1, pageSize: 20, userName: '', ipaddr: '', status: '' })

const statusChips = [{ label: '全部结果', value: '' }, { label: '成功', value: '0' }, { label: '失败', value: '1' }]
const hasFilter = computed(() => !!(queryParams.userName || queryParams.ipaddr || queryParams.status || dateRange.value.length))

const rangeText = computed(() => { if (!total.value) return '0 条'; const s = (queryParams.pageNum - 1) * queryParams.pageSize + 1; return `${s}–${Math.min(queryParams.pageNum * queryParams.pageSize, total.value)} / ${total.value}` })

function getList() {
  loading.value = true
  listLogininfor(addDateRange(queryParams, dateRange.value)).then(res => {
    logininforList.value = res.rows
    total.value = res.total
    loading.value = false
  }).catch(() => { loading.value = false })
}

function setStatus(v) { queryParams.status = v; handleQuery() }
function handleQuery() { queryParams.pageNum = 1; getList() }
function resetQuery() {
  queryParams.userName = ''
  queryParams.ipaddr = ''
  queryParams.status = ''
  dateRange.value = []
  handleQuery()
}

function handleUnlock(row) {
  ElMessageBox.confirm(`是否确认解锁账户「${row.userName}」？`, '解锁账户', {
    confirmButtonText: '确定', cancelButtonText: '取消'
  }).then(() => unlockLogininfor(row.userName)).then(() => {
    ElMessage.success('解锁成功')
  }).catch(() => {})
}

function handleDelete(row) {
  ElMessageBox.confirm('是否确认删除该登录日志？', '删除日志', {
    confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => delLogininfor(row.infoId)).then(() => {
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}

function handleClean() {
  ElMessageBox.confirm('是否确认清空所有登录日志？', '清空日志', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => cleanLogininfor()).then(() => {
    ElMessage.success('清空成功')
    getList()
  }).catch(() => {})
}

function handleExport() {
  download('monitor/logininfor/export', { ...queryParams }, `logininfor_${new Date().getTime()}.xlsx`)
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
:deep(.el-table__row:hover) .rowact { opacity: 1; }
</style>
