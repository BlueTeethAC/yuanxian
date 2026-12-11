<template>
  <div class="yx-role">
    <div class="page-head">
      <div>
        <h1>角色管理</h1>
        <p>角色对应一套菜单权限与数据范围。点击行在右侧编辑。</p>
      </div>
      <div class="btns">
        <button v-hasPermi="['system:role:export']" class="btn" @click="handleExport">导出</button>
        <button v-hasPermi="['system:role:add']" class="btn pri" @click="handleAdd">
          <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>
          新增角色
        </button>
      </div>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <div class="search">
        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>
        <input v-model="queryParams.roleName" placeholder="角色名称" @keyup.enter="handleQuery" />
        <span class="sep" />
        <input v-model="queryParams.roleKey" class="mono" placeholder="权限字符" @keyup.enter="handleQuery" />
        <span class="k kbd">/</span>
      </div>
      <button v-for="s in statusChips" :key="s.value" class="chip" :class="{ on: queryParams.status === s.value }" @click="setStatus(s.value)">{{ s.label }}</button>
      <button v-if="hasFilter" class="chip" @click="resetQuery">清除筛选</button>
      <span class="hint">{{ total }} 条</span>
    </div>

    <!-- 列表 -->
    <div class="panel">
      <el-table v-loading="loading" :data="roleList" row-key="roleId" highlight-current-row @row-click="openRow">
        <el-table-column label="角色" min-width="200">
          <template #default="{ row }">
            <div class="who">
              <i>{{ (row.roleName || '?').slice(0, 1) }}</i>
              <div>
                <b>{{ row.roleName }}</b>
                <small class="mono">{{ row.roleKey }}</small>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="数据权限" min-width="150">
          <template #default="{ row }"><span class="scope">{{ scopeText(row.dataScope) }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><span class="st" :class="row.status === '0' ? 'ok' : 'off'">{{ statusText(row.status) }}</span></template>
        </el-table-column>
        <el-table-column label="创建时间" width="120">
          <template #default="{ row }"><span class="mono">{{ parseTime(row.createTime, '{y}-{m}-{d}') }}</span></template>
        </el-table-column>
        <el-table-column label="" width="106" align="right">
          <template #default="{ row }">
            <span class="rowact" @click.stop>
              <button v-if="row.roleId !== 1" v-hasPermi="['system:role:edit']" class="rbtn" title="数据权限" @click="openDataScope(row)">
                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M1 12s4-7 11-7 11 7 11 7-4 7-11 7-11-7-11-7z"/><circle cx="12" cy="12" r="3"/></svg>
              </button>
              <button v-if="row.roleId !== 1" v-hasPermi="['system:role:remove']" class="rbtn danger" title="删除" @click="handleDelete(row)">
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
    <YxDrawer
      v-model="drawer.open"
      :title="drawer.title"
      :subtitle="drawer.subtitle"
      :initial="drawer.initial"
      width="440px"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <div class="sect">
          <div class="lbl">{{ form.roleId ? '角色资料' : '角色信息' }}</div>
          <div class="row2">
            <el-form-item label="角色名称" prop="roleName" class="grow">
              <el-input v-model="form.roleName" placeholder="角色名称" maxlength="30" />
            </el-form-item>
            <el-form-item label="权限字符" prop="roleKey" class="grow">
              <el-input v-model="form.roleKey" class="mono" placeholder="如 common" maxlength="100" />
            </el-form-item>
          </div>
          <div class="row2">
            <el-form-item label="显示顺序" prop="roleSort" class="grow">
              <el-input-number v-model="form.roleSort" :min="0" controls-position="right" style="width: 100%" />
            </el-form-item>
            <el-form-item label="状态" prop="status" class="grow">
              <YxSegment v-model="form.status" :options="statusOptions" />
            </el-form-item>
          </div>
          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注" />
          </el-form-item>
        </div>

        <div class="sect">
          <div class="lblbar">
            <div class="lbl">菜单权限</div>
            <div class="lblact">
              <button type="button" class="linkbtn" @click="checkAllMenu(true)">全选</button>
              <button type="button" class="linkbtn" @click="checkAllMenu(false)">清空</button>
            </div>
          </div>
          <el-tree
            ref="menuTreeRef"
            class="perm-tree"
            :data="menuOptions"
            show-checkbox
            node-key="id"
            :props="{ label: 'label', children: 'children' }"
          />
        </div>
      </el-form>
      <template #footer>
        <button class="btn" @click="drawer.open = false">取消</button>
        <button v-if="form.roleId" v-hasPermi="['system:role:edit']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '保存修改' }}</button>
        <button v-else v-hasPermi="['system:role:add']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '创建角色' }}</button>
      </template>
    </YxDrawer>

    <!-- 数据权限抽屉 -->
    <YxDrawer v-model="scopeDrawer.open" title="数据权限" :subtitle="scopeDrawer.subtitle" initial="数">
      <el-form label-position="top" @submit.prevent>
        <div class="sect">
          <div class="lbl">权限范围</div>
          <el-form-item>
            <el-select v-model="scopeForm.dataScope" style="width: 100%">
              <el-option v-for="d in scopeOptions" :key="d.value" :label="d.label" :value="d.value" />
            </el-select>
          </el-form-item>
        </div>
        <div v-if="scopeForm.dataScope === '2'" class="sect">
          <div class="lbl">可见部门（自定义）</div>
          <el-tree
            ref="deptTreeRef"
            class="perm-tree"
            :data="deptOptions"
            show-checkbox
            node-key="id"
            :props="{ label: 'label', children: 'children' }"
            default-expand-all
            check-strictly
          />
        </div>
      </el-form>
      <template #footer>
        <button class="btn" @click="scopeDrawer.open = false">取消</button>
        <button v-hasPermi="['system:role:edit']" class="btn pri" :disabled="saving" @click="submitDataScope">{{ saving ? '保存中…' : '保存' }}</button>
      </template>
    </YxDrawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listRole, getRole, addRole, updateRole, delRole, dataScope, roleDeptTree } from '@/api/system/role'
import { menuTreeselect, roleMenuTreeselect } from '@/api/system/menu'
import { useDict } from '@/store/modules/dict'
import { download } from '@/utils/request'
import { parseTime } from '@/utils/yx'
import YxDrawer from '@/components/YxDrawer/index.vue'
import YxSegment from '@/components/YxSegment/index.vue'

defineOptions({ name: 'SystemRole' })

const { yx_normal_disable } = useDict('yx_normal_disable')

const loading = ref(false)
const roleList = ref([])
const total = ref(0)
const menuOptions = ref([])
const deptOptions = ref([])
const saving = ref(false)
const formRef = ref(null)
const menuTreeRef = ref(null)
const deptTreeRef = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 20, roleName: '', roleKey: '', status: '' })

const drawer = reactive({ open: false, title: '', subtitle: '', initial: '' })
const scopeDrawer = reactive({ open: false, subtitle: '' })
const form = ref({})
const scopeForm = ref({})

const statusChips = computed(() => [{ label: '全部状态', value: '' }, ...(yx_normal_disable.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue }))])
const statusText = s => (yx_normal_disable.value || []).find(d => d.dictValue === s)?.dictLabel || (s === '0' ? '正常' : '停用')
const statusOptions = computed(() => (yx_normal_disable.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue })))
const hasFilter = computed(() => !!(queryParams.roleName || queryParams.roleKey || queryParams.status))

/** 数据权限口径（与后端枚举一致） */
const scopeOptions = [
  { value: '1', label: '全部数据权限' },
  { value: '2', label: '自定义数据权限' },
  { value: '3', label: '本部门数据权限' },
  { value: '4', label: '本部门及以下数据权限' },
  { value: '5', label: '仅本人数据权限' }
]
const scopeText = v => scopeOptions.find(d => d.value === v)?.label || '-'

const rangeText = computed(() => {
  if (!total.value) return '0 条'
  const start = (queryParams.pageNum - 1) * queryParams.pageSize + 1
  const end = Math.min(queryParams.pageNum * queryParams.pageSize, total.value)
  return `${start}–${end} / ${total.value}`
})

const rules = {
  roleName: [{ required: true, message: '角色名称不能为空', trigger: 'blur' }],
  roleKey: [{ required: true, message: '权限字符不能为空', trigger: 'blur' }],
  roleSort: [{ required: true, message: '显示顺序不能为空', trigger: 'blur' }]
}

function getList() {
  loading.value = true
  listRole(queryParams).then(res => {
    roleList.value = res.rows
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
  queryParams.roleName = ''
  queryParams.roleKey = ''
  queryParams.status = ''
  handleQuery()
}

/** 树里所有叶子节点 key */
function leafKeys(nodes) {
  const keys = []
  const walk = list => (list || []).forEach(n => {
    if (n.children && n.children.length) walk(n.children)
    else keys.push(n.id)
  })
  walk(nodes)
  return keys
}

/** 打开行：详情 + 该角色已勾选的菜单 */
function openRow(row) {
  getRole(row.roleId).then(res => {
    form.value = res.data
    drawer.title = res.data.roleName
    drawer.subtitle = `${res.data.roleKey} · 创建于 ${parseTime(res.data.createTime, '{y}-{m}-{d}')}`
    drawer.initial = (res.data.roleName || '?').slice(0, 1)
    drawer.open = true
    nextTick(() => formRef.value?.clearValidate())
    roleMenuTreeselect(row.roleId).then(r => {
      menuOptions.value = r.menus || []
      // 只回填叶子节点，父级按子级勾选情况自动呈现半选 / 全选
      const leaves = leafKeys(menuOptions.value)
      nextTick(() => menuTreeRef.value?.setCheckedKeys((r.checkedKeys || []).filter(k => leaves.includes(k))))
    })  })
}

/** 新增 */
function handleAdd() {
  form.value = { roleId: undefined, roleName: '', roleKey: '', roleSort: 0, status: '0', remark: '', menuIds: [] }
  drawer.title = '新增角色'
  drawer.subtitle = '填写角色信息后创建'
  drawer.initial = '+'
  drawer.open = true
  nextTick(() => formRef.value?.clearValidate())
  menuTreeselect().then(r => {
    menuOptions.value = r.data || []
    nextTick(() => menuTreeRef.value?.setCheckedKeys([]))
  })
}
function checkAllMenu(checked) {
  menuTreeRef.value?.setCheckedKeys(checked ? leafKeys(menuOptions.value) : [])
}

/** 选中的菜单（半选的父级一并提交） */
function checkedMenuIds() {
  if (!menuTreeRef.value) return []
  return [...menuTreeRef.value.getCheckedKeys(), ...menuTreeRef.value.getHalfCheckedKeys()]
}

/** 提交 */
function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    saving.value = true
    const payload = { ...form.value, menuIds: checkedMenuIds() }
    const isEdit = !!form.value.roleId
    const req = isEdit ? updateRole(payload) : addRole(payload)
    req.then(() => {
      ElMessage.success(isEdit ? '修改成功' : '新增成功')
      saving.value = false
      drawer.open = false
      getList()
    }).catch(() => { saving.value = false })
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(`是否确认删除角色「${row.roleName}」？`, '删除角色', {
    confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => delRole(row.roleId)).then(() => {
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}

/** 数据权限 */
function openDataScope(row) {
  roleDeptTree(row.roleId).then(res => {
    deptOptions.value = res.depts || []
    scopeForm.value = { roleId: row.roleId, roleName: row.roleName, dataScope: row.dataScope || '1' }
    scopeDrawer.subtitle = row.roleName
    scopeDrawer.open = true
    nextTick(() => deptTreeRef.value?.setCheckedKeys(res.checkedKeys || []))
  })
}

function submitDataScope() {
  saving.value = true
  const deptIds = scopeForm.value.dataScope === '2' && deptTreeRef.value ? deptTreeRef.value.getCheckedKeys() : []
  dataScope({ ...scopeForm.value, deptIds }).then(() => {
    ElMessage.success('修改成功')
    saving.value = false
    scopeDrawer.open = false
    getList()
  }).catch(() => { saving.value = false })
}

function handleExport() {
  download('system/role/export', { ...queryParams }, `role_${new Date().getTime()}.xlsx`)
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
.scope { font-size: 12.5px; color: var(--yx-text-2); }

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
.lblbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.lblact { display: flex; gap: 12px; }
.linkbtn { border: 0; background: transparent; color: var(--yx-accent); font-size: 12px; cursor: pointer; font-family: inherit; padding: 0; }
.linkbtn:hover { color: var(--yx-accent-hover); }
.perm-tree { border: 1px solid var(--yx-line); border-radius: var(--yx-r-s); padding: 8px; max-height: 300px; overflow: auto; background: var(--yx-bg); }
.perm-tree :deep(.el-tree-node__content) { height: 28px; }
</style>
