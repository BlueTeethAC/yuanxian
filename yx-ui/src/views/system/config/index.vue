<template>
  <div class="yx-config">
    <div class="page-head">
      <div>
        <h1>参数设置</h1>
        <p>系统运行参数，如初始密码、验证码开关。点击行在右侧编辑。</p>
      </div>
      <div class="btns">
        <button v-hasPermi="['system:config:remove']" class="btn" @click="handleRefreshCache">刷新缓存</button>
        <button v-hasPermi="['system:config:export']" class="btn" @click="handleExport">导出</button>
        <button v-hasPermi="['system:config:add']" class="btn pri" @click="handleAdd">
          <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>
          新增参数
        </button>
      </div>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <div class="search">
        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>
        <input v-model="queryParams.configName" placeholder="参数名称" @keyup.enter="handleQuery" />
        <span class="sep" />
        <input v-model="queryParams.configKey" class="mono" placeholder="参数键名" @keyup.enter="handleQuery" />
      </div>
      <button v-for="s in typeChips" :key="s.value" class="chip" :class="{ on: queryParams.configType === s.value }" @click="setType(s.value)">{{ s.label }}</button>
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
      <el-table v-loading="loading" :data="configList" row-key="configId" highlight-current-row @row-click="openRow">
        <el-table-column label="参数" min-width="220">
          <template #default="{ row }">
            <div class="who">
              <i>{{ (row.configKey || '?').slice(0, 1).toUpperCase() }}</i>
              <div>
                <b>{{ row.configName }}</b>
                <small class="mono">{{ row.configKey }}</small>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="参数键值" min-width="150">
          <template #default="{ row }"><span class="mono val">{{ row.configValue }}</span></template>
        </el-table-column>
        <el-table-column label="系统内置" width="100">
          <template #default="{ row }"><span class="st" :class="row.configType === 'Y' ? 'ok' : 'off'">{{ row.configType === 'Y' ? '是' : '否' }}</span></template>
        </el-table-column>
        <el-table-column label="创建时间" width="120">
          <template #default="{ row }"><span class="mono">{{ parseTime(row.createTime, '{y}-{m}-{d}') }}</span></template>
        </el-table-column>
        <el-table-column label="" width="40" align="right">
          <template #default="{ row }">
            <span class="rowact" @click.stop>
              <button v-hasPermi="['system:config:remove']" class="rbtn danger" title="删除" @click="handleDelete(row)">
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
    <YxDrawer v-model="drawer.open" :title="drawer.title" :subtitle="drawer.subtitle" :initial="drawer.initial">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <div class="sect">
          <div class="lbl">{{ form.configId ? '参数资料' : '参数信息' }}</div>
          <el-form-item label="参数名称" prop="configName">
            <el-input v-model="form.configName" placeholder="参数名称" maxlength="100" />
          </el-form-item>
          <div class="row2">
            <el-form-item label="参数键名" prop="configKey" class="grow">
              <el-input v-model="form.configKey" class="mono" placeholder="如 sys.user.initPassword" maxlength="100" />
            </el-form-item>
            <el-form-item label="参数键值" prop="configValue" class="grow">
              <el-input v-model="form.configValue" class="mono" placeholder="参数键值" maxlength="500" />
            </el-form-item>
          </div>
          <div class="row2">
            <el-form-item label="系统内置" prop="configType" class="grow">
              <YxSegment v-model="form.configType" :options="typeOptions" />
            </el-form-item>
            <el-form-item label="备注" class="grow">
              <el-input v-model="form.remark" placeholder="备注" maxlength="500" />
            </el-form-item>
          </div>
        </div>
      </el-form>
      <template #footer>
        <button class="btn" @click="drawer.open = false">取消</button>
        <button v-if="form.configId" v-hasPermi="['system:config:edit']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '保存修改' }}</button>
        <button v-else v-hasPermi="['system:config:add']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '创建参数' }}</button>
      </template>
    </YxDrawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listConfig, getConfig, addConfig, updateConfig, delConfig, refreshCache } from '@/api/system/config'
import { useDict } from '@/store/modules/dict'
import { download } from '@/utils/request'
import { addDateRange, parseTime } from '@/utils/yx'
import YxDrawer from '@/components/YxDrawer/index.vue'
import YxSegment from '@/components/YxSegment/index.vue'

defineOptions({ name: 'SystemConfig' })

const { yx_yes_no } = useDict('yx_yes_no')

const loading = ref(false)
const configList = ref([])
const total = ref(0)
const dateRange = ref([])
const saving = ref(false)
const formRef = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 20, configName: '', configKey: '', configType: '' })

const drawer = reactive({ open: false, title: '', subtitle: '', initial: '' })
const form = ref({})

const typeChips = computed(() => [{ label: '全部类型', value: '' }, ...(yx_yes_no.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue }))])
const typeOptions = computed(() => (yx_yes_no.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue })))
const hasFilter = computed(() => !!(queryParams.configName || queryParams.configKey || queryParams.configType || dateRange.value.length))

const rangeText = computed(() => {
  if (!total.value) return '0 条'
  const start = (queryParams.pageNum - 1) * queryParams.pageSize + 1
  const end = Math.min(queryParams.pageNum * queryParams.pageSize, total.value)
  return `${start}–${end} / ${total.value}`
})

const rules = {
  configName: [{ required: true, message: '参数名称不能为空', trigger: 'blur' }],
  configKey: [{ required: true, message: '参数键名不能为空', trigger: 'blur' }],
  configValue: [{ required: true, message: '参数键值不能为空', trigger: 'blur' }]
}

function getList() {
  loading.value = true
  listConfig(addDateRange(queryParams, dateRange.value)).then(res => {
    configList.value = res.rows
    total.value = res.total
    loading.value = false
  }).catch(() => { loading.value = false })
}

function setType(v) {
  queryParams.configType = v
  handleQuery()
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.configName = ''
  queryParams.configKey = ''
  queryParams.configType = ''
  dateRange.value = []
  handleQuery()
}

function openRow(row) {
  getConfig(row.configId).then(res => {
    form.value = res.data
    drawer.title = res.data.configName
    drawer.subtitle = `${res.data.configKey} · 创建于 ${parseTime(res.data.createTime, '{y}-{m}-{d}')}`
    drawer.initial = (res.data.configName || '?').slice(0, 1)
    drawer.open = true
    nextTick(() => formRef.value?.clearValidate())
  })
}

function handleAdd() {
  form.value = { configId: undefined, configName: '', configKey: '', configValue: '', configType: 'N', remark: '' }
  drawer.title = '新增参数'
  drawer.subtitle = '填写参数信息后创建'
  drawer.initial = '+'
  drawer.open = true
  nextTick(() => formRef.value?.clearValidate())
}

function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    saving.value = true
    const isEdit = !!form.value.configId
    const req = isEdit ? updateConfig(form.value) : addConfig(form.value)
    req.then(() => {
      ElMessage.success(isEdit ? '修改成功' : '新增成功')
      saving.value = false
      drawer.open = false
      getList()
    }).catch(() => { saving.value = false })
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(`是否确认删除参数「${row.configName}」？`, '删除参数', {
    confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => delConfig(row.configId)).then(() => {
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}

function handleRefreshCache() {
  refreshCache().then(() => {
    ElMessage.success('刷新成功')
  })
}

function handleExport() {
  download('system/config/export', { ...queryParams }, `config_${new Date().getTime()}.xlsx`)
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
.daterange { margin-left: 2px; }

.foot { display: flex; justify-content: space-between; align-items: center; padding: 10px 14px; font-size: 11px; color: var(--yx-text-3); border-top: 1px solid var(--yx-line); }
.pg { justify-content: flex-end; }

.who { display: flex; align-items: center; gap: 11px; }
.who i { width: 28px; height: 28px; border-radius: 7px; background: var(--yx-panel-3); display: grid; place-items: center; font-style: normal; font-size: 11.5px; color: var(--yx-text-2); font-weight: var(--yx-fw-regular); flex: none; }
.who b { display: block; font-weight: var(--yx-fw-medium); font-size: 13px; line-height: 1.25; color: var(--yx-text); }
.who small { display: block; font-size: 11px; color: var(--yx-text-3); line-height: 1.25; }
.val { font-size: 12.5px; color: var(--yx-text-2); }

.rowact { opacity: 0; transition: opacity var(--yx-d-hover); display: inline-flex; }
:deep(.el-table__row:hover) .rowact,
:deep(.el-table__row.current-row) .rowact { opacity: 1; }
:deep(.el-table__row) { cursor: pointer; }
:deep(.el-table__row.current-row) > td:first-child { box-shadow: inset 2px 0 0 var(--yx-accent); }
:deep(.el-table__body tr.current-row > td.el-table__cell) { background: var(--yx-panel-2); }

.sect { margin-bottom: 20px; }
.sect > .lbl { margin-bottom: 10px; }
.row2 { display: grid; grid-template-columns: 1fr 1fr; gap: 0 12px; }
.grow { min-width: 0; }
</style>
