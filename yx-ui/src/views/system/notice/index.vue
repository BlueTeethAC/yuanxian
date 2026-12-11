<template>
  <div class="yx-notice">
    <div class="page-head">
      <div>
        <h1>通知公告</h1>
        <p>系统通知与公告。点击行在右侧编辑。</p>
      </div>
      <div class="btns">
        <button v-hasPermi="['system:notice:add']" class="btn pri" @click="handleAdd">
          <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>
          新增公告
        </button>
      </div>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <div class="search">
        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>
        <input v-model="queryParams.noticeTitle" placeholder="公告标题" @keyup.enter="handleQuery" />
      </div>
      <button v-for="s in typeChips" :key="s.value" class="chip" :class="{ on: queryParams.noticeType === s.value }" @click="setType(s.value)">{{ s.label }}</button>
      <button v-if="hasFilter" class="chip" @click="resetQuery">清除筛选</button>
      <span class="hint">{{ total }} 条</span>
    </div>

    <!-- 列表 -->
    <div class="panel">
      <el-table v-loading="loading" :data="noticeList" row-key="noticeId" highlight-current-row @row-click="openRow">
        <el-table-column label="公告" min-width="260">
          <template #default="{ row }">
            <div class="ntitle">
              <span class="pill">{{ typeText(row.noticeType) }}</span>
              <b>{{ row.noticeTitle }}</b>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><span class="st" :class="row.status === '0' ? 'ok' : 'off'">{{ statusText(row.status) }}</span></template>
        </el-table-column>
        <el-table-column label="创建人" width="110" prop="createBy">
          <template #default="{ row }">{{ row.createBy || '-' }}</template>
        </el-table-column>
        <el-table-column label="创建时间" width="120">
          <template #default="{ row }"><span class="mono">{{ parseTime(row.createTime, '{y}-{m}-{d}') }}</span></template>
        </el-table-column>
        <el-table-column label="" width="40" align="right">
          <template #default="{ row }">
            <span class="rowact" @click.stop>
              <button v-hasPermi="['system:notice:remove']" class="rbtn danger" title="删除" @click="handleDelete(row)">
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
    <YxDrawer v-model="drawer.open" :title="drawer.title" :subtitle="drawer.subtitle" :initial="drawer.initial" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <div class="sect">
          <div class="lbl">{{ form.noticeId ? '公告资料' : '公告信息' }}</div>
          <el-form-item label="公告标题" prop="noticeTitle">
            <el-input v-model="form.noticeTitle" placeholder="公告标题" maxlength="50" />
          </el-form-item>
          <div class="row2">
            <el-form-item label="公告类型" prop="noticeType" class="grow">
              <YxSegment v-model="form.noticeType" :options="typeOptions" />
            </el-form-item>
            <el-form-item label="状态" prop="status" class="grow">
              <YxSegment v-model="form.status" :options="statusOptions" />
            </el-form-item>
          </div>
          <el-form-item label="内容">
            <el-input v-model="form.noticeContent" type="textarea" :rows="10" placeholder="公告内容（富文本编辑器方案待定，暂用纯文本）" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <button class="btn" @click="drawer.open = false">取消</button>
        <button v-if="form.noticeId" v-hasPermi="['system:notice:edit']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '保存修改' }}</button>
        <button v-else v-hasPermi="['system:notice:add']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '创建公告' }}</button>
      </template>
    </YxDrawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listNotice, getNotice, addNotice, updateNotice, delNotice } from '@/api/system/notice'
import { useDict } from '@/store/modules/dict'
import { parseTime } from '@/utils/yx'
import YxDrawer from '@/components/YxDrawer/index.vue'
import YxSegment from '@/components/YxSegment/index.vue'

defineOptions({ name: 'SystemNotice' })

const { yx_notice_type, yx_notice_status } = useDict('yx_notice_type', 'yx_notice_status')

const loading = ref(false)
const noticeList = ref([])
const total = ref(0)
const saving = ref(false)
const formRef = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 20, noticeTitle: '', noticeType: '', status: '' })

const drawer = reactive({ open: false, title: '', subtitle: '', initial: '' })
const form = ref({})

const typeChips = computed(() => [{ label: '全部类型', value: '' }, ...(yx_notice_type.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue }))])
const typeText = t => (yx_notice_type.value || []).find(d => d.dictValue === t)?.dictLabel || t
const typeOptions = computed(() => (yx_notice_type.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue })))
const statusText = s => (yx_notice_status.value || []).find(d => d.dictValue === s)?.dictLabel || (s === '0' ? '正常' : '关闭')
const statusOptions = computed(() => (yx_notice_status.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue })))
const hasFilter = computed(() => !!(queryParams.noticeTitle || queryParams.noticeType))

const rangeText = computed(() => {
  if (!total.value) return '0 条'
  const start = (queryParams.pageNum - 1) * queryParams.pageSize + 1
  const end = Math.min(queryParams.pageNum * queryParams.pageSize, total.value)
  return `${start}–${end} / ${total.value}`
})

const rules = {
  noticeTitle: [{ required: true, message: '公告标题不能为空', trigger: 'blur' }],
  noticeType: [{ required: true, message: '公告类型不能为空', trigger: 'change' }]
}

function getList() {
  loading.value = true
  listNotice(queryParams).then(res => {
    noticeList.value = res.rows
    total.value = res.total
    loading.value = false
  }).catch(() => { loading.value = false })
}

function setType(v) {
  queryParams.noticeType = v
  handleQuery()
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.noticeTitle = ''
  queryParams.noticeType = ''
  handleQuery()
}

function openRow(row) {
  getNotice(row.noticeId).then(res => {
    form.value = res.data
    drawer.title = res.data.noticeTitle
    drawer.subtitle = `创建于 ${parseTime(res.data.createTime, '{y}-{m}-{d}')}`
    drawer.initial = (res.data.noticeTitle || '?').slice(0, 1)
    drawer.open = true
    nextTick(() => formRef.value?.clearValidate())
  })
}

function handleAdd() {
  form.value = { noticeId: undefined, noticeTitle: '', noticeType: '1', noticeContent: '', status: '0' }
  drawer.title = '新增公告'
  drawer.subtitle = '填写公告信息后创建'
  drawer.initial = '+'
  drawer.open = true
  nextTick(() => formRef.value?.clearValidate())
}

function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    saving.value = true
    const isEdit = !!form.value.noticeId
    const req = isEdit ? updateNotice(form.value) : addNotice(form.value)
    req.then(() => {
      ElMessage.success(isEdit ? '修改成功' : '新增成功')
      saving.value = false
      drawer.open = false
      getList()
    }).catch(() => { saving.value = false })
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(`是否确认删除公告「${row.noticeTitle}」？`, '删除公告', {
    confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => delNotice(row.noticeId)).then(() => {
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
}
.hint { font-family: var(--yx-mono); font-size: 11px; color: var(--yx-text-3); margin-left: 6px; }

.foot { display: flex; justify-content: space-between; align-items: center; padding: 10px 14px; font-size: 11px; color: var(--yx-text-3); border-top: 1px solid var(--yx-line); }
.pg { justify-content: flex-end; }

.ntitle { display: flex; align-items: center; gap: 10px; }
.ntitle b { font-weight: var(--yx-fw-medium); font-size: 13px; color: var(--yx-text); }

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
