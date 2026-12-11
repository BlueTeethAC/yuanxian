<template>
  <div class="yx-dept">
    <div class="page-head">
      <div>
        <h1>部门管理</h1>
        <p>组织架构树。点击行在右侧编辑。</p>
      </div>
      <div class="btns">
        <button v-hasPermi="['system:dept:add']" class="btn pri" @click="handleAdd">
          <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>
          新增部门
        </button>
      </div>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <div class="search">
        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>
        <input v-model="queryParams.deptName" placeholder="部门名称" @keyup.enter="handleQuery" />
      </div>
      <button v-for="s in statusChips" :key="s.value" class="chip" :class="{ on: queryParams.status === s.value }" @click="setStatus(s.value)">{{ s.label }}</button>
      <button v-if="hasFilter" class="chip" @click="resetQuery">清除筛选</button>
    </div>

    <!-- 列表（树形表格） -->
    <div class="panel">
      <el-table
        v-loading="loading"
        :data="deptList"
        row-key="deptId"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        default-expand-all
        @row-click="openRow"
      >
        <el-table-column label="部门名称" min-width="240">
          <template #default="{ row }">
            <div class="dname" :class="{ dim: row.status === '1' }">{{ row.deptName }}</div>
          </template>
        </el-table-column>
        <el-table-column label="排序" width="70" prop="orderNum" />
        <el-table-column label="负责人" width="120">
          <template #default="{ row }">{{ row.leader || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }"><span class="st" :class="row.status === '0' ? 'ok' : 'off'">{{ statusText(row.status) }}</span></template>
        </el-table-column>
        <el-table-column label="创建时间" width="120">
          <template #default="{ row }"><span class="mono">{{ parseTime(row.createTime, '{y}-{m}-{d}') }}</span></template>
        </el-table-column>
        <el-table-column label="" width="40" align="right">
          <template #default="{ row }">
            <span class="rowact" @click.stop>
              <button v-hasPermi="['system:dept:remove']" class="rbtn danger" title="删除" @click="handleDelete(row)">
                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"><path d="M5 7h14M10 7V5h4v2M7 7l1 13h8l1-13"/></svg>
              </button>
            </span>
          </template>
        </el-table-column>
      </el-table>
      <div class="foot"><span class="mono">共 {{ deptCount }} 个节点</span></div>
    </div>

    <!-- 编辑 / 新增抽屉 -->
    <YxDrawer
      v-model="drawer.open"
      :title="drawer.title"
      :subtitle="drawer.subtitle"
      :initial="drawer.initial"
      width="440px"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <div class="sect">
          <div class="lbl">{{ form.deptId ? '部门资料' : '部门信息' }}</div>
          <div class="row2">
            <el-form-item label="上级部门" class="grow">
              <el-tree-select
                v-model="form.parentId"
                :data="deptOptions"
                :props="{ label: 'deptName', children: 'children' }"
                node-key="deptId"
                check-strictly
                default-expand-all
                placeholder="选择上级部门"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="显示排序" prop="orderNum" class="grow">
              <el-input-number v-model="form.orderNum" :min="0" controls-position="right" style="width: 100%" />
            </el-form-item>
          </div>
          <div class="row2">
            <el-form-item label="部门名称" prop="deptName" class="grow">
              <el-input v-model="form.deptName" placeholder="部门名称" maxlength="30" />
            </el-form-item>
            <el-form-item label="负责人" class="grow">
              <el-input v-model="form.leader" placeholder="负责人" maxlength="20" />
            </el-form-item>
          </div>
          <div class="row2">
            <el-form-item label="联系电话" class="grow">
              <el-input v-model="form.phone" class="mono" placeholder="联系电话" maxlength="11" />
            </el-form-item>
            <el-form-item label="邮箱" class="grow">
              <el-input v-model="form.email" placeholder="邮箱" maxlength="50" />
            </el-form-item>
          </div>
          <div class="switchrow">
            <span>部门状态 · {{ form.status === '0' ? '正常' : '停用' }}</span>
            <el-switch v-model="form.status" active-value="0" inactive-value="1" />
          </div>
        </div>
      </el-form>
      <template #footer>
        <button class="btn" @click="drawer.open = false">取消</button>
        <button v-if="form.deptId" v-hasPermi="['system:dept:edit']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '保存修改' }}</button>
        <button v-else v-hasPermi="['system:dept:add']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '创建部门' }}</button>
      </template>
    </YxDrawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listDept, listDeptExclude, getDept, addDept, updateDept, delDept } from '@/api/system/dept'
import { useDict } from '@/store/modules/dict'
import { parseTime, handleTree } from '@/utils/yx'
import YxDrawer from '@/components/YxDrawer/index.vue'

defineOptions({ name: 'SystemDept' })

const { yx_normal_disable } = useDict('yx_normal_disable')

const loading = ref(false)
const deptList = ref([])
const deptCount = ref(0)
const deptOptions = ref([])
const saving = ref(false)
const formRef = ref(null)

const queryParams = reactive({ deptName: '', status: '' })

const drawer = reactive({ open: false, title: '', subtitle: '', initial: '' })
const form = ref({})

const statusChips = computed(() => [{ label: '全部状态', value: '' }, ...(yx_normal_disable.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue }))])
const statusText = s => (yx_normal_disable.value || []).find(d => d.dictValue === s)?.dictLabel || (s === '0' ? '正常' : '停用')
const hasFilter = computed(() => !!(queryParams.deptName || queryParams.status))

const rules = {
  parentId: [{ required: true, message: '上级部门不能为空', trigger: 'blur' }],
  deptName: [{ required: true, message: '部门名称不能为空', trigger: 'blur' }],
  orderNum: [{ required: true, message: '显示排序不能为空', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }]
}

function getList() {
  loading.value = true
  listDept(queryParams).then(res => {
    deptList.value = handleTree(res.data, 'deptId', 'parentId', 0)
    deptCount.value = (res.data || []).length
    loading.value = false
  }).catch(() => { loading.value = false })
}

function setStatus(v) {
  queryParams.status = v
  getList()
}

function handleQuery() {
  getList()
}

function resetQuery() {
  queryParams.deptName = ''
  queryParams.status = ''
  getList()
}

/** 打开行：详情 + 上级部门选项（排除自己子树） */
function openRow(row) {
  getDept(row.deptId).then(res => {
    form.value = res.data
    drawer.title = res.data.deptName
    drawer.subtitle = `创建于 ${parseTime(res.data.createTime, '{y}-{m}-{d}')}`
    drawer.initial = (res.data.deptName || '?').slice(0, 1)
    drawer.open = true
    nextTick(() => formRef.value?.clearValidate())
  })
  listDeptExclude(row.deptId).then(res => {
    deptOptions.value = handleTree(res.data, 'deptId', 'parentId', 0)
  })
}

/** 新增 */
function handleAdd() {
  form.value = { deptId: undefined, parentId: 0, deptName: '', orderNum: 0, leader: '', phone: '', email: '', status: '0' }
  drawer.title = '新增部门'
  drawer.subtitle = '填写部门信息后创建'
  drawer.initial = '+'
  drawer.open = true
  nextTick(() => formRef.value?.clearValidate())
  listDept().then(res => {
    deptOptions.value = handleTree(res.data, 'deptId', 'parentId', 0)
  })
}

/** 提交 */
function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    saving.value = true
    const isEdit = !!form.value.deptId
    const req = isEdit ? updateDept(form.value) : addDept(form.value)
    req.then(() => {
      ElMessage.success(isEdit ? '修改成功' : '新增成功')
      saving.value = false
      drawer.open = false
      getList()
    }).catch(() => { saving.value = false })
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(`是否确认删除部门「${row.deptName}」？`, '删除部门', {
    confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => delDept(row.deptId)).then(() => {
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

.foot { display: flex; justify-content: space-between; align-items: center; padding: 10px 14px; font-size: 11px; color: var(--yx-text-3); border-top: 1px solid var(--yx-line); }

.dname { display: inline-block; vertical-align: middle; color: var(--yx-text); font-size: 13px; }
.dname.dim { opacity: 0.55; }

.rowact { opacity: 0; transition: opacity var(--yx-d-hover); display: inline-flex; }
:deep(.el-table__row:hover) .rowact { opacity: 1; }
:deep(.el-table__row) { cursor: pointer; }

.sect { margin-bottom: 20px; }
.sect > .lbl { margin-bottom: 10px; }
.row2 { display: grid; grid-template-columns: 1fr 1fr; gap: 0 12px; }
.grow { min-width: 0; }
.switchrow { display: flex; align-items: center; justify-content: space-between; padding: 6px 11px; border: 1px solid var(--yx-line); border-radius: var(--yx-r-s); }
.switchrow span { font-size: 12.5px; color: var(--yx-text-2); }
</style>
