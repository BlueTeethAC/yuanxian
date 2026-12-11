<template>
  <div class="yx-online">
    <div class="page-head">
      <div>
        <h1>在线用户</h1>
        <p>当前活跃会话，可强制下线。</p>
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
      <button v-if="hasFilter" class="chip" @click="resetQuery">清除筛选</button>
      <span class="hint">{{ total }} 人在线</span>
    </div>

    <!-- 列表 -->
    <div class="panel">
      <el-table v-loading="loading" :data="onlineList" row-key="tokenId">
        <el-table-column label="用户" min-width="180">
          <template #default="{ row }">
            <div class="who">
              <i>{{ (row.userName || '?').slice(0, 1).toUpperCase() }}</i>
              <div>
                <b>{{ row.userName }}</b>
                <small>{{ row.deptName || '-' }}</small>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="主机" width="140">
          <template #default="{ row }"><span class="mono small">{{ row.ipaddr }}</span></template>
        </el-table-column>
        <el-table-column label="登录地点" min-width="140">
          <template #default="{ row }"><span class="small">{{ row.loginLocation || '-' }}</span></template>
        </el-table-column>
        <el-table-column label="浏览器" min-width="120">
          <template #default="{ row }"><span class="small">{{ row.browser || '-' }}</span></template>
        </el-table-column>
        <el-table-column label="登录时间" width="160">
          <template #default="{ row }"><span class="mono small">{{ parseTime(row.loginTime) }}</span></template>
        </el-table-column>
        <el-table-column label="" width="40" align="right">
          <template #default="{ row }">
            <span class="rowact" @click.stop>
              <button v-hasPermi="['monitor:online:batchLogout']" class="rbtn danger" title="强退" @click="handleForceLogout(row)">
                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9"/></svg>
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
import { listOnline, forceLogout } from '@/api/monitor/operlog'
import { parseTime } from '@/utils/yx'

defineOptions({ name: 'MonitorOnline' })

const loading = ref(false)
const onlineList = ref([])
const total = ref(0)

const queryParams = reactive({ pageNum: 1, pageSize: 20, userName: '', ipaddr: '' })

const hasFilter = computed(() => !!(queryParams.userName || queryParams.ipaddr))

const rangeText = computed(() => { if (!total.value) return '0 条'; const s = (queryParams.pageNum - 1) * queryParams.pageSize + 1; return `${s}–${Math.min(queryParams.pageNum * queryParams.pageSize, total.value)} / ${total.value}` })

function getList() {
  loading.value = true
  listOnline(queryParams).then(res => {
    onlineList.value = res.rows
    total.value = res.total
    loading.value = false
  }).catch(() => { loading.value = false })
}

function handleQuery() { queryParams.pageNum = 1; getList() }
function resetQuery() {
  queryParams.userName = ''
  queryParams.ipaddr = ''
  handleQuery()
}

function handleForceLogout(row) {
  ElMessageBox.confirm(`是否确认强退用户「${row.userName}」？`, '强退用户', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => forceLogout(row.tokenId)).then(() => {
    ElMessage.success('已强退')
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

.who { display: flex; align-items: center; gap: 11px; }
.who i { width: 28px; height: 28px; border-radius: 7px; background: var(--yx-panel-3); display: grid; place-items: center; font-style: normal; font-size: 11.5px; color: var(--yx-text-2); font-weight: var(--yx-fw-regular); flex: none; }
.who b { display: block; font-weight: var(--yx-fw-medium); font-size: 13px; line-height: 1.25; color: var(--yx-text); }
.who small { display: block; font-size: 11px; color: var(--yx-text-3); line-height: 1.25; }
.small { font-size: 11.5px; }

.rowact { opacity: 0; transition: opacity var(--yx-d-hover); display: inline-flex; }
:deep(.el-table__row:hover) .rowact { opacity: 1; }
</style>
