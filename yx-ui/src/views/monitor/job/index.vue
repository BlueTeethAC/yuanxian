<template>
  <div class="yx-job">
    <div class="page-head">
      <div>
        <h1>定时任务</h1>
        <p>Quartz 调度任务，点击行在右侧编辑。</p>
      </div>
      <div class="btns">
                <button v-hasPermi="['monitor:job:list']" class="btn" @click="$router.push('/monitor/job-log')">任务日志</button>
        <button v-hasPermi="['monitor:job:export']" class="btn" @click="handleExport">导出</button>
        <button v-hasPermi="['monitor:job:add']" class="btn pri" @click="handleAdd">
          <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>
          新增任务
        </button>
      </div>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <div class="search">
        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>
        <input v-model="queryParams.jobName" placeholder="任务名称" @keyup.enter="handleQuery" />
        <span class="sep" />
        <input v-model="queryParams.jobGroup" class="mono" placeholder="任务组名" @keyup.enter="handleQuery" />
      </div>
      <button v-for="s in statusChips" :key="s.value" class="chip" :class="{ on: queryParams.status === s.value }" @click="setStatus(s.value)">{{ s.label }}</button>
      <button v-if="hasFilter" class="chip" @click="resetQuery">清除筛选</button>
      <span class="hint">{{ total }} 条</span>
    </div>

    <!-- 列表 -->
    <div class="panel">
      <el-table v-loading="loading" :data="jobList" row-key="jobId" highlight-current-row @row-click="openRow">
        <el-table-column label="任务" min-width="200">
          <template #default="{ row }">
            <div class="mod">
              <b>{{ row.jobName }}</b>
              <small class="mono">{{ row.invokeTarget }}</small>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="任务组" width="110" prop="jobGroup" />
        <el-table-column label="Cron" min-width="140">
          <template #default="{ row }"><span class="mono small">{{ row.cronExpression }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <span class="st" :class="row.status === '0' ? 'ok' : 'off'">{{ row.status === '0' ? '运行' : '暂停' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="" width="110" align="right">
          <template #default="{ row }">
            <span class="rowact" @click.stop>
              <button v-hasPermi="['monitor:job:changeStatus']" class="rbtn" :title="row.status === '0' ? '暂停' : '恢复'" @click="handleToggle(row)">
                <svg v-if="row.status === '0'" width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"><path d="M8 5v14M16 5v14"/></svg>
                <svg v-else width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M7 5l12 7-12 7z"/></svg>
              </button>
              <button v-hasPermi="['monitor:job:changeStatus']" class="rbtn" title="执行一次" @click="handleRun(row)">
                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14M13 6l6 6-6 6"/></svg>
              </button>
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

    <!-- 编辑 / 新增抽屉 -->
    <YxDrawer v-model="drawer.open" :title="drawer.title" :subtitle="drawer.subtitle" :initial="drawer.initial" width="460px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <div class="sect">
          <div class="lbl">{{ form.jobId ? '任务资料' : '任务信息' }}</div>
          <div class="row2">
            <el-form-item label="任务名称" prop="jobName" class="grow">
              <el-input v-model="form.jobName" placeholder="任务名称" maxlength="64" />
            </el-form-item>
            <el-form-item label="任务组名" prop="jobGroup" class="grow">
              <el-input v-model="form.jobGroup" class="mono" placeholder="如 DEFAULT" maxlength="64" />
            </el-form-item>
          </div>
          <el-form-item label="调用目标字符串" prop="invokeTarget">
            <el-input v-model="form.invokeTarget" class="mono" placeholder="如 yxTask.yxNoParams" maxlength="500" />
          </el-form-item>
          <el-form-item label="Cron 表达式" prop="cronExpression">
            <el-input v-model="form.cronExpression" class="mono" placeholder="如 0/10 * * * * ?" maxlength="255" />
          </el-form-item>
          <div class="row2">
              <el-form-item label="状态" prop="status" class="grow">
              <YxSegment v-model="form.status" :options="statusOptions" />
            </el-form-item>
          </div>
          <div class="row2">
            <el-form-item label="执行策略" prop="misfirePolicy" class="grow">
              <el-select v-model="form.misfirePolicy" style="width: 100%">
                <el-option v-for="m in misfireOptions" :key="m.value" :label="m.label" :value="m.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="是否并发" prop="concurrent" class="grow">
              <YxSegment v-model="form.concurrent" :options="concurrentOptions" />
            </el-form-item>
          </div>
          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <button class="btn" @click="drawer.open = false">取消</button>
        <button v-if="form.jobId" v-hasPermi="['monitor:job:edit']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '保存修改' }}</button>
        <button v-else v-hasPermi="['monitor:job:add']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '创建任务' }}</button>
      </template>
    </YxDrawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listJob, getJob, addJob, updateJob, changeJobStatus, runJob, delJob } from '@/api/monitor/job'
import { useDict } from '@/store/modules/dict'
import { download } from '@/utils/request'
import YxDrawer from '@/components/YxDrawer/index.vue'
import YxSegment from '@/components/YxSegment/index.vue'

defineOptions({ name: 'MonitorJob' })

const { yx_job_status } = useDict('yx_job_status')

const loading = ref(false)
const jobList = ref([])
const total = ref(0)
const saving = ref(false)
const formRef = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 20, jobName: '', jobGroup: '', status: '' })

const drawer = reactive({ open: false, title: '', subtitle: '', initial: '' })
const form = ref({})

const statusChips = computed(() => [{ label: '全部状态', value: '' }, ...(yx_job_status.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue }))])
const statusOptions = computed(() => (yx_job_status.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue })))
const hasFilter = computed(() => !!(queryParams.jobName || queryParams.jobGroup || queryParams.status))

/** 执行策略（与后端 ScheduleConstants 一致） */
const misfireOptions = [
  { value: '0', label: '默认' },
  { value: '1', label: '立即执行' },
  { value: '2', label: '执行一次' },
  { value: '3', label: '放弃执行' }
]
const concurrentOptions = [
  { value: '0', label: '允许' },
  { value: '1', label: '禁止' }
]

const rangeText = computed(() => { if (!total.value) return '0 条'; const s = (queryParams.pageNum - 1) * queryParams.pageSize + 1; return `${s}–${Math.min(queryParams.pageNum * queryParams.pageSize, total.value)} / ${total.value}` })

const rules = {
  jobName: [{ required: true, message: '任务名称不能为空', trigger: 'blur' }],
  jobGroup: [{ required: true, message: '任务组名不能为空', trigger: 'blur' }],
  invokeTarget: [{ required: true, message: '调用目标字符串不能为空', trigger: 'blur' }],
  cronExpression: [{ required: true, message: 'Cron 表达式不能为空', trigger: 'blur' }]
}

function getList() {
  loading.value = true
  listJob(queryParams).then(res => {
    jobList.value = res.rows
    total.value = res.total
    loading.value = false
  }).catch(() => { loading.value = false })
}

function setStatus(v) { queryParams.status = v; handleQuery() }
function handleQuery() { queryParams.pageNum = 1; getList() }
function resetQuery() {
  queryParams.jobName = ''
  queryParams.jobGroup = ''
  queryParams.status = ''
  handleQuery()
}

function openRow(row) {
  getJob(row.jobId).then(res => {
    form.value = res.data
    drawer.title = res.data.jobName
    drawer.subtitle = `${res.data.jobGroup} · #${res.data.jobId}`
    drawer.initial = (res.data.jobName || '?').slice(0, 1)
    drawer.open = true
    nextTick(() => formRef.value?.clearValidate())
  })
}

function handleAdd() {
  form.value = { jobId: undefined, jobName: '', jobGroup: 'DEFAULT', invokeTarget: '', cronExpression: '', misfirePolicy: '3', concurrent: '1', status: '0', remark: '' }
  drawer.title = '新增任务'
  drawer.subtitle = '填写任务信息后创建'
  drawer.initial = '+'
  drawer.open = true
  nextTick(() => formRef.value?.clearValidate())
}

function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    saving.value = true
    const isEdit = !!form.value.jobId
    const req = isEdit ? updateJob(form.value) : addJob(form.value)
    req.then(() => {
      ElMessage.success(isEdit ? '修改成功' : '新增成功')
      saving.value = false
      drawer.open = false
      getList()
    }).catch(() => { saving.value = false })
  })
}

function handleToggle(row) {
  const next = row.status === '0' ? '1' : '0'
  const action = next === '0' ? '恢复' : '暂停'
  ElMessageBox.confirm(`是否确认${action}任务「${row.jobName}」？`, action + '任务', {
    confirmButtonText: '确定', cancelButtonText: '取消'
  }).then(() => changeJobStatus(row.jobId, next)).then(() => {
    ElMessage.success(action + '成功')
    getList()
  }).catch(() => {})
}

function handleRun(row) {
  ElMessageBox.confirm(`是否确认立即执行一次任务「${row.jobName}」？`, '执行任务', {
    confirmButtonText: '确定', cancelButtonText: '取消'
  }).then(() => runJob(row.jobId, row.jobGroup)).then(() => {
    ElMessage.success('已触发执行')
  }).catch(() => {})
}

function handleDelete(row) {
  ElMessageBox.confirm(`是否确认删除任务「${row.jobName}」？`, '删除任务', {
    confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => delJob(row.jobId)).then(() => {
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}



function handleExport() {
  download('monitor/job/export', { ...queryParams }, `job_${new Date().getTime()}.xlsx`)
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

.sect { margin-bottom: 20px; }
.sect > .lbl { margin-bottom: 10px; }
.row2 { display: grid; grid-template-columns: 1fr 1fr; gap: 0 12px; }
.grow { min-width: 0; }
</style>
