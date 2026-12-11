<template>
  <div class="yx-dict">
    <div class="page-head">
      <div>
        <h1>字典管理</h1>
        <p>字典类型与字典数据。点击行在右侧编辑，字典数据在抽屉内二级进入。</p>
      </div>
      <div class="btns">
        <button v-hasPermi="['system:dict:remove']" class="btn" @click="handleRefreshCache">刷新缓存</button>
        <button v-hasPermi="['system:dict:export']" class="btn" @click="handleExport">导出</button>
        <button v-hasPermi="['system:dict:add']" class="btn pri" @click="handleAdd">
          <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>
          新增字典
        </button>
      </div>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <div class="search">
        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>
        <input v-model="queryParams.dictName" placeholder="字典名称" @keyup.enter="handleQuery" />
        <span class="sep" />
        <input v-model="queryParams.dictType" class="mono" placeholder="字典类型" @keyup.enter="handleQuery" />
      </div>
      <button v-for="s in statusChips" :key="s.value" class="chip" :class="{ on: queryParams.status === s.value }" @click="setStatus(s.value)">{{ s.label }}</button>
      <button v-if="hasFilter" class="chip" @click="resetQuery">清除筛选</button>
      <span class="hint">{{ total }} 条</span>
    </div>

    <!-- 列表 -->
    <div class="panel">
      <el-table v-loading="loading" :data="typeList" row-key="dictId" highlight-current-row @row-click="openRow">
        <el-table-column label="字典" min-width="220">
          <template #default="{ row }">
            <div class="who">
              <i>{{ (row.dictName || '?').slice(0, 1) }}</i>
              <div>
                <b>{{ row.dictName }}</b>
                <small class="mono">{{ row.dictType }}</small>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><span class="st" :class="row.status === '0' ? 'ok' : 'off'">{{ statusText(row.status) }}</span></template>
        </el-table-column>
        <el-table-column label="备注" min-width="160" :show-overflow-tooltip="true">
          <template #default="{ row }"><span class="muted">{{ row.remark || '-' }}</span></template>
        </el-table-column>
        <el-table-column label="创建时间" width="120">
          <template #default="{ row }"><span class="mono">{{ parseTime(row.createTime, '{y}-{m}-{d}') }}</span></template>
        </el-table-column>
        <el-table-column label="" width="80" align="right">
          <template #default="{ row }">
            <span class="rowact" @click.stop>
              <button v-hasPermi="['system:dict:list']" class="rbtn" title="字典数据" @click="openData(row)">
                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M4 6h16M4 12h16M4 18h10"/></svg>
              </button>
              <button v-hasPermi="['system:dict:remove']" class="rbtn danger" title="删除" @click="handleDelete(row)">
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

    <!-- 类型编辑 / 新增抽屉 -->
    <YxDrawer v-model="drawer.open" :title="drawer.title" :subtitle="drawer.subtitle" :initial="drawer.initial">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <div class="sect">
          <div class="lbl">{{ form.dictId ? '字典资料' : '字典信息' }}</div>
          <div class="row2">
            <el-form-item label="字典名称" prop="dictName" class="grow">
              <el-input v-model="form.dictName" placeholder="字典名称" maxlength="100" />
            </el-form-item>
            <el-form-item label="字典类型" prop="dictType" class="grow">
              <el-input v-model="form.dictType" class="mono" placeholder="如 yx_user_sex" maxlength="100" />
            </el-form-item>
          </div>
          <div class="row2">
            <el-form-item label="显示状态" prop="status" class="grow">
              <YxSegment v-model="form.status" :options="statusOptions" />
            </el-form-item>
            <el-form-item label="备注" class="grow">
              <el-input v-model="form.remark" placeholder="备注" maxlength="500" />
            </el-form-item>
          </div>
        </div>
      </el-form>
      <template #footer>
        <button class="btn" @click="drawer.open = false">取消</button>
        <button v-if="form.dictId" v-hasPermi="['system:dict:edit']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '保存修改' }}</button>
        <button v-else v-hasPermi="['system:dict:add']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '创建字典' }}</button>
      </template>
    </YxDrawer>

    <!-- 字典数据抽屉（二级） -->
    <YxDrawer v-model="dataDrawer.open" :title="dataDrawer.title" :subtitle="dataDrawer.subtitle" initial="D" width="480px">
      <div class="databar">
        <span class="mono dim">{{ dataQuery.dictType }} · {{ dataTotal }} 项</span>
        <button v-hasPermi="['system:dict:add']" class="btn sm" @click="handleAddData">
          <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>
          新增数据
        </button>
      </div>
      <el-table v-loading="dataLoading" :data="dataList" row-key="dictCode" @row-click="openDataRow">
        <el-table-column label="标签" min-width="120" prop="dictLabel" />
        <el-table-column label="键值" width="90">
          <template #default="{ row }"><span class="mono">{{ row.dictValue }}</span></template>
        </el-table-column>
        <el-table-column label="排序" width="60" prop="dictSort" />
        <el-table-column label="" width="40" align="right">
          <template #default="{ row }">
            <span @click.stop>
              <button v-hasPermi="['system:dict:remove']" class="rbtn danger" title="删除" @click="handleDeleteData(row)">
                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"><path d="M5 7h14M10 7V5h4v2M7 7l1 13h8l1-13"/></svg>
              </button>
            </span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 数据编辑表单（内嵌在抽屉底部区域） -->
      <div v-if="dataFormVisible" class="dataform">
        <div class="lbl">{{ dataForm.dictCode ? '编辑数据' : '新增数据' }}</div>
        <el-form ref="dataFormRef" :model="dataForm" :rules="dataRules" label-position="top" @submit.prevent>
          <div class="row2">
            <el-form-item label="数据标签" prop="dictLabel" class="grow">
              <el-input v-model="dataForm.dictLabel" placeholder="数据标签" maxlength="100" />
            </el-form-item>
            <el-form-item label="数据键值" prop="dictValue" class="grow">
              <el-input v-model="dataForm.dictValue" class="mono" placeholder="数据键值" maxlength="100" />
            </el-form-item>
          </div>
          <div class="row2">
            <el-form-item label="显示排序" prop="dictSort" class="grow">
              <el-input-number v-model="dataForm.dictSort" :min="0" controls-position="right" style="width: 100%" />
            </el-form-item>
            <el-form-item label="状态" prop="status" class="grow">
              <YxSegment v-model="dataForm.status" :options="statusOptions" />
            </el-form-item>
          </div>
          <div class="row2">
            <el-form-item label="回显样式" class="grow">
              <el-input v-model="dataForm.listClass" placeholder="如 primary / danger" maxlength="100" />
            </el-form-item>
            <el-form-item label="默认" class="grow">
              <YxSegment v-model="dataForm.isDefault" :options="yesNoOptions" />
            </el-form-item>
          </div>
          <el-form-item label="备注">
            <el-input v-model="dataForm.remark" placeholder="备注" maxlength="500" />
          </el-form-item>
        </el-form>
        <div class="dataform-foot">
          <button class="btn" @click="dataFormVisible = false">取消</button>
          <button v-hasPermi="['system:dict:edit']" class="btn pri" :disabled="saving" @click="submitDataForm">{{ saving ? '保存中…' : '保存' }}</button>
        </div>
      </div>
    </YxDrawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listType, getType, addType, updateType, delType, refreshCache, listData, addData, updateData, delData } from '@/api/system/dict'
import { useDict } from '@/store/modules/dict'
import { useDictStore } from '@/store/modules/dict'
import { download } from '@/utils/request'
import { parseTime } from '@/utils/yx'
import YxDrawer from '@/components/YxDrawer/index.vue'
import YxSegment from '@/components/YxSegment/index.vue'

defineOptions({ name: 'SystemDict' })

const dictStore = useDictStore()
const { yx_normal_disable, yx_yes_no } = useDict('yx_normal_disable', 'yx_yes_no')

const loading = ref(false)
const typeList = ref([])
const total = ref(0)
const saving = ref(false)
const formRef = ref(null)
const dataFormRef = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 20, dictName: '', dictType: '', status: '' })

const drawer = reactive({ open: false, title: '', subtitle: '', initial: '' })
const dataDrawer = reactive({ open: false, title: '', subtitle: '' })
const form = ref({})

const dataLoading = ref(false)
const dataList = ref([])
const dataTotal = ref(0)
const dataQuery = reactive({ pageNum: 1, pageSize: 100, dictType: '' })
const dataFormVisible = ref(false)
const dataForm = ref({})

const statusChips = computed(() => [{ label: '全部状态', value: '' }, ...(yx_normal_disable.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue }))])
const statusText = s => (yx_normal_disable.value || []).find(d => d.dictValue === s)?.dictLabel || (s === '0' ? '正常' : '停用')
const statusOptions = computed(() => (yx_normal_disable.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue })))
const yesNoOptions = computed(() => (yx_yes_no.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue })))
const hasFilter = computed(() => !!(queryParams.dictName || queryParams.dictType || queryParams.status))

const rangeText = computed(() => {
  if (!total.value) return '0 条'
  const start = (queryParams.pageNum - 1) * queryParams.pageSize + 1
  const end = Math.min(queryParams.pageNum * queryParams.pageSize, total.value)
  return `${start}–${end} / ${total.value}`
})

const rules = {
  dictName: [{ required: true, message: '字典名称不能为空', trigger: 'blur' }],
  dictType: [{ required: true, message: '字典类型不能为空', trigger: 'blur' }]
}
const dataRules = {
  dictLabel: [{ required: true, message: '数据标签不能为空', trigger: 'blur' }],
  dictValue: [{ required: true, message: '数据键值不能为空', trigger: 'blur' }],
  dictSort: [{ required: true, message: '显示排序不能为空', trigger: 'blur' }]
}

function getList() {
  loading.value = true
  listType(queryParams).then(res => {
    typeList.value = res.rows
    total.value = res.total
    loading.value = false
  }).catch(() => { loading.value = false })
}

function setStatus(v) {
  queryParams.status = v
  handleQuery()
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.dictName = ''
  queryParams.dictType = ''
  queryParams.status = ''
  handleQuery()
}

/** 打开类型行 */
function openRow(row) {
  getType(row.dictId).then(res => {
    form.value = res.data
    drawer.title = res.data.dictName
    drawer.subtitle = `${res.data.dictType} · 创建于 ${parseTime(res.data.createTime, '{y}-{m}-{d}')}`
    drawer.initial = (res.data.dictName || '?').slice(0, 1)
    drawer.open = true
    nextTick(() => formRef.value?.clearValidate())
  })
}

function handleAdd() {
  form.value = { dictId: undefined, dictName: '', dictType: '', status: '0', remark: '' }
  drawer.title = '新增字典'
  drawer.subtitle = '填写字典信息后创建'
  drawer.initial = '+'
  drawer.open = true
  nextTick(() => formRef.value?.clearValidate())
}

function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    saving.value = true
    const isEdit = !!form.value.dictId
    const req = isEdit ? updateType(form.value) : addType(form.value)
    req.then(() => {
      ElMessage.success(isEdit ? '修改成功' : '新增成功')
      saving.value = false
      drawer.open = false
      dictStore.cleanDict()
      getList()
    }).catch(() => { saving.value = false })
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(`是否确认删除字典「${row.dictName}」？`, '删除字典', {
    confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => delType(row.dictId)).then(() => {
    ElMessage.success('删除成功')
    dictStore.cleanDict()
    getList()
  }).catch(() => {})
}

/** 打开字典数据二级抽屉 */
function openData(row) {
  dataQuery.dictType = row.dictType
  dataDrawer.title = `字典数据 · ${row.dictName}`
  dataDrawer.subtitle = row.dictType
  dataFormVisible.value = false
  dataDrawer.open = true
  getDataList()
}

function getDataList() {
  dataLoading.value = true
  listData(dataQuery).then(res => {
    dataList.value = res.rows
    dataTotal.value = res.total
    dataLoading.value = false
  }).catch(() => { dataLoading.value = false })
}

function handleAddData() {
  dataForm.value = { dictCode: undefined, dictType: dataQuery.dictType, dictLabel: '', dictValue: '', dictSort: 0, listClass: '', isDefault: 'N', status: '0', remark: '' }
  dataFormVisible.value = true
  nextTick(() => dataFormRef.value?.clearValidate())
}

function openDataRow(row) {
  dataForm.value = { ...row }
  dataFormVisible.value = true
  nextTick(() => dataFormRef.value?.clearValidate())
}

function submitDataForm() {
  dataFormRef.value.validate(valid => {
    if (!valid) return
    saving.value = true
    const isEdit = !!dataForm.value.dictCode
    const req = isEdit ? updateData(dataForm.value) : addData(dataForm.value)
    req.then(() => {
      ElMessage.success(isEdit ? '修改成功' : '新增成功')
      saving.value = false
      dataFormVisible.value = false
      dictStore.cleanDict()
      getDataList()
    }).catch(() => { saving.value = false })
  })
}

function handleDeleteData(row) {
  ElMessageBox.confirm(`是否确认删除字典数据「${row.dictLabel}」？`, '删除数据', {
    confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => delData(row.dictCode)).then(() => {
    ElMessage.success('删除成功')
    dictStore.cleanDict()
    getDataList()
  }).catch(() => {})
}

function handleRefreshCache() {
  refreshCache().then(() => {
    ElMessage.success('刷新成功')
    dictStore.cleanDict()
  })
}

function handleExport() {
  download('system/dict/type/export', { ...queryParams }, `dict_${new Date().getTime()}.xlsx`)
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

.rowact { opacity: 0; transition: opacity var(--yx-d-hover); display: inline-flex; }
:deep(.el-table__row:hover) .rowact,
:deep(.el-table__row.current-row) .rowact { opacity: 1; }
:deep(.el-table__row) { cursor: pointer; }
:deep(.el-table__row.current-row) > td:first-child { box-shadow: inset 2px 0 0 var(--yx-accent); }
:deep(.el-table__body tr.current-row > td.el-table__cell) { background: var(--yx-panel-2); }

.databar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.dataform { border-top: 1px solid var(--yx-line); margin-top: 14px; padding-top: 14px; }
.dataform > .lbl { margin-bottom: 10px; }
.dataform-foot { display: flex; justify-content: flex-end; gap: 8px; }

.sect { margin-bottom: 20px; }
.sect > .lbl { margin-bottom: 10px; }
.row2 { display: grid; grid-template-columns: 1fr 1fr; gap: 0 12px; }
.grow { min-width: 0; }
</style>
