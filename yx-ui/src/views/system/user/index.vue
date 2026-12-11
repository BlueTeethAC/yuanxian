<template>
  <div class="yx-user">
    <div class="page-head">
      <div>
        <h1>用户管理</h1>
        <p>系统账号、角色与部门归属。点击任意行在右侧编辑，不弹窗。</p>
      </div>
      <div class="btns">
        <button v-hasPermi="['system:user:import']" class="btn" @click="handleImport">导入</button>
        <button v-hasPermi="['system:user:export']" class="btn" @click="handleExport">导出</button>
        <button v-hasPermi="['system:user:add']" class="btn pri" @click="handleAdd">
          <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>
          新增用户
        </button>
      </div>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <div class="search">
        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>
        <input v-model="queryParams.userName" placeholder="用户名称" @keyup.enter="handleQuery" />
        <span class="sep" />
        <input v-model="queryParams.phonenumber" class="mono" placeholder="手机号码" @keyup.enter="handleQuery" />
        <span class="k kbd">/</span>
      </div>

      <button v-for="s in statusChips" :key="s.value" class="chip" :class="{ on: queryParams.status === s.value }" @click="setStatus(s.value)">{{ s.label }}</button>

      <span class="sp" />

      <el-popover placement="bottom-end" :width="260" trigger="click" popper-class="yx-dept-pop" @show="deptPopOpen = true" @hide="deptPopOpen = false">
        <template #reference>
          <button class="chip" :class="{ on: queryParams.deptId }">部门：{{ deptLabel || '全部' }}</button>
        </template>
        <el-input v-model="deptName" placeholder="搜索部门" clearable size="small" />
        <el-tree
          ref="deptTreeRef"
          class="dept-tree"
          :data="deptOptions"
          :props="{ label: 'label', children: 'children' }"
          node-key="id"
          default-expand-all
          highlight-current
          :expand-on-click-node="false"
          :filter-node-method="filterNode"
          @node-click="handleDeptClick"
        />
      </el-popover>

      <el-date-picker
        v-model="dateRange"
        class="range"
        type="daterange"
        value-format="YYYY-MM-DD"
        range-separator="-"
        start-placeholder="创建时间"
        end-placeholder="结束"
        unlink-panels
        @change="handleQuery"
      />

      <button v-if="hasFilter" class="chip" @click="resetQuery">清除筛选</button>
      <span class="hint">{{ total }} 条</span>
    </div>

    <!-- 列表 -->
    <div class="panel">
      <el-table v-loading="loading" :data="userList" row-key="userId" :current-row-key="currentId" highlight-current-row @row-click="openRow">
        <el-table-column label="用户" min-width="200">
          <template #default="{ row }">
            <div class="who">
              <i>{{ (row.nickName || row.userName || '?').slice(0, 1) }}</i>
              <div>
                <b>{{ row.nickName || '-' }}</b>
                <small class="mono">{{ row.userName }}</small>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="部门" prop="dept.deptName" min-width="130" :show-overflow-tooltip="true">
          <template #default="{ row }">{{ row.dept && row.dept.deptName || '-' }}</template>
        </el-table-column>
        <el-table-column label="手机号码" prop="phonenumber" width="130">
          <template #default="{ row }"><span class="mono">{{ row.phonenumber || '-' }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><span class="st" :class="row.status === '0' ? 'ok' : 'off'">{{ statusText(row.status) }}</span></template>
        </el-table-column>
        <el-table-column label="创建时间" width="120">
          <template #default="{ row }"><span class="mono">{{ parseTime(row.createTime, '{y}-{m}-{d}') }}</span></template>
        </el-table-column>
        <el-table-column label="" width="76" align="right">
          <template #default="{ row }">
            <span class="rowact" @click.stop>
              <button v-if="row.userId !== 1" v-hasPermi="['system:user:resetPwd']" class="rbtn" title="重置密码" @click="handleResetPwd(row)">
                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><rect x="5" y="10" width="14" height="10" rx="2"/><path d="M8 10V7a4 4 0 0 1 8 0v3"/></svg>
              </button>
              <button v-if="row.userId !== 1" v-hasPermi="['system:user:remove']" class="rbtn danger" title="删除" @click="handleDelete(row)">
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

    <!-- 行编辑 / 新增 抽屉 -->
    <YxDrawer
      v-model="drawer.open"
      :title="drawer.title"
      :subtitle="drawer.subtitle"
      :initial="drawer.initial"
      :before-close="beforeDrawerClose"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <div class="sect">
          <div class="lbl">归属</div>
          <el-form-item label="归属部门" prop="deptId">
            <el-tree-select
              v-model="form.deptId"
              :data="deptOptions"
              :props="{ label: 'label', children: 'children' }"
              node-key="id"
              check-strictly
              default-expand-all
              placeholder="请选择归属部门"
              style="width: 100%"
            />
          </el-form-item>
          <div class="row2">
            <el-form-item label="岗位" prop="postIds" class="grow">
              <el-select v-model="form.postIds" multiple placeholder="请选择岗位" style="width: 100%">
                <el-option v-for="p in postOptions" :key="p.postId" :label="p.postName" :value="p.postId" :disabled="p.status === '1'" />
              </el-select>
            </el-form-item>
            <el-form-item label="角色" prop="roleIds" class="grow">
              <el-select v-model="form.roleIds" multiple placeholder="请选择角色" style="width: 100%">
                <el-option v-for="r in roleOptions" :key="r.roleId" :label="r.roleName" :value="r.roleId" :disabled="r.status === '1'" />
              </el-select>
            </el-form-item>
          </div>
        </div>

        <div class="sect">
          <div class="lbl">{{ form.userId ? '编辑资料' : '账号信息' }}</div>
          <div class="row2">
            <el-form-item v-if="!form.userId" label="用户名称" prop="userName" class="grow">
              <el-input v-model="form.userName" placeholder="登录账号" maxlength="30" />
            </el-form-item>
            <el-form-item label="用户昵称" prop="nickName" class="grow">
              <el-input v-model="form.nickName" placeholder="显示名称" maxlength="30" />
            </el-form-item>
          </div>
          <el-form-item v-if="!form.userId" label="用户密码" prop="password">
            <el-input v-model="form.password" type="password" placeholder="留空则使用初始密码" maxlength="20" show-password />
          </el-form-item>
          <div class="row2">
            <el-form-item label="手机号码" prop="phonenumber" class="grow">
              <el-input v-model="form.phonenumber" placeholder="手机号码" maxlength="11" class="mono" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email" class="grow">
              <el-input v-model="form.email" placeholder="邮箱" maxlength="50" />
            </el-form-item>
          </div>
          <el-form-item label="性别" prop="sex">
            <YxSegment v-model="form.sex" :options="sexOptions" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="备注" />
          </el-form-item>
        </div>

        <div class="sect">
          <div class="lbl">安全</div>
          <div class="switchrow">
            <span>账号状态{{ form.status === '0' ? ' · 正常' : ' · 停用' }}</span>
            <el-switch v-model="form.status" active-value="0" inactive-value="1" />
          </div>
          <button v-if="form.userId" v-hasPermi="['system:user:resetPwd']" type="button" class="btn full" @click="handleResetPwd(form)">重置密码</button>
        </div>
      </el-form>
      <template #footer>
        <button class="btn" @click="drawer.open = false">取消</button>
        <button v-if="form.userId" v-hasPermi="['system:user:edit']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '保存修改' }}</button>
        <button v-else v-hasPermi="['system:user:add']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '创建用户' }}</button>
      </template>
    </YxDrawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted, onActivated, onDeactivated, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listUser, getUser, addUser, updateUser, delUser, resetUserPwd, deptTreeSelect, getConfigKey } from '@/api/system/user'
import { useDict } from '@/store/modules/dict'
import request, { download } from '@/utils/request'
import { addDateRange, parseTime } from '@/utils/yx'
import { checkPermi } from '@/utils/permission'
import useCommandStore from '@/store/modules/command'
import YxDrawer from '@/components/YxDrawer/index.vue'
import YxSegment from '@/components/YxSegment/index.vue'

defineOptions({ name: 'SystemUser' })

// 字典 key 用 yx_ 前缀（与库里的字典类型一致）
const { yx_normal_disable, yx_user_sex } = useDict('yx_normal_disable', 'yx_user_sex')
const command = useCommandStore()

const loading = ref(false)
const userList = ref([])
const total = ref(0)
const currentId = ref(null)
const deptOptions = ref([])
const deptName = ref('')
const deptTreeRef = ref(null)
const postOptions = ref([])
const roleOptions = ref([])
const dateRange = ref([])
const initPassword = ref('')
const saving = ref(false)
const formRef = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 20, userName: '', phonenumber: '', status: '', deptId: undefined })

const drawer = reactive({ open: false, title: '', subtitle: '', initial: '' })
const form = ref({})

// 字典项字段是 dictLabel / dictValue
const statusChips = computed(() => [{ label: '全部状态', value: '' }, ...(yx_normal_disable.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue }))])
const statusText = s => (yx_normal_disable.value || []).find(d => d.dictValue === s)?.dictLabel || (s === '0' ? '正常' : '停用')
const sexOptions = computed(() => (yx_user_sex.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue })))
const deptLabel = computed(() => {
  let name = ''
  const walk = list => (list || []).some(n => { if (n.id === queryParams.deptId) { name = n.label; return true } walk(n.children); return false })
  walk(deptOptions.value)
  return name
})
const hasFilter = computed(() => !!(queryParams.userName || queryParams.phonenumber || queryParams.status || queryParams.deptId || dateRange.value.length))
const rangeText = computed(() => {
  if (!total.value) return '0 条'
  const start = (queryParams.pageNum - 1) * queryParams.pageSize + 1
  const end = Math.min(queryParams.pageNum * queryParams.pageSize, total.value)
  return `${start}–${end} / ${total.value}`
})

const rules = {
  userName: [
    { required: true, message: '用户名称不能为空', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名称长度必须介于 2 和 20 之间', trigger: 'blur' }
  ],
  nickName: [{ required: true, message: '用户昵称不能为空', trigger: 'blur' }],
  password: [{ min: 5, max: 20, message: '用户密码长度必须介于 5 和 20 之间', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }],
  phonenumber: [{ pattern: /^1[3-9][0-9]\d{8}$/, message: '请输入正确的手机号码', trigger: 'blur' }]
}

/** 查询用户列表 */
function getList() {
  loading.value = true
  listUser(addDateRange(queryParams, dateRange.value)).then(res => {
    userList.value = res.rows
    total.value = res.total
    loading.value = false
  }).catch(() => { loading.value = false })
}

/** 部门下拉树 */
function getDeptTree() {
  deptTreeSelect().then(res => { deptOptions.value = res.data })
}

function filterNode(value, data) {
  if (!value) return true
  return data.label.indexOf(value) !== -1
}
watch(deptName, v => deptTreeRef.value?.filter(v))

function setStatus(v) {
  queryParams.status = v
  handleQuery()
}

function handleDeptClick(data) {
  queryParams.deptId = data.id
  document.activeElement && document.activeElement.blur()
  handleQuery()
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.userName = ''
  queryParams.phonenumber = ''
  queryParams.status = ''
  queryParams.deptId = undefined
  dateRange.value = []
  deptTreeRef.value?.setCurrentKey(null)
  handleQuery()
}

/** 打开行：拉详情后开抽屉 */
function openRow(row) {
  currentId.value = row.userId
  getUser(row.userId).then(res => {
    Object.assign(form.value, res.data, { postIds: res.postIds || [], roleIds: res.roleIds || [] })
    postOptions.value = res.posts || []
    roleOptions.value = res.roles || []
    drawer.title = res.data.nickName || res.data.userName
    drawer.subtitle = `${res.data.userName} · 创建于 ${parseTime(res.data.createTime, '{y}-{m}-{d}')}`
    drawer.initial = (res.data.nickName || res.data.userName || '?').slice(0, 1)
    drawer.open = true
    nextTick(() => formRef.value?.clearValidate())
  })
}

/** 新增 */
function handleAdd() {
  currentId.value = null
  form.value = { userId: undefined, deptId: undefined, userName: '', nickName: '', password: initPassword.value, phonenumber: '', email: '', sex: '', status: '0', remark: '', postIds: [], roleIds: [] }
  getUser().then(res => {
    postOptions.value = res.posts || []
    roleOptions.value = res.roles || []
    drawer.title = '新增用户'
    drawer.subtitle = '填写账号信息后创建'
    drawer.initial = '+'
    drawer.open = true
    nextTick(() => formRef.value?.clearValidate())
  })
}

async function beforeDrawerClose() {
  if (saving.value) return false
  return true
}

/** 提交 */
function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    saving.value = true
    const isEdit = !!form.value.userId
    const req = isEdit ? updateUser(form.value) : addUser(form.value)
    req.then(() => {
      ElMessage.success(isEdit ? '修改成功' : '新增成功')
      saving.value = false
      drawer.open = false
      getList()
    }).catch(() => { saving.value = false })
  })
}

/** 删除 */
function handleDelete(row) {
  ElMessageBox.confirm(`是否确认删除用户「${row.nickName || row.userName}」？`, '删除用户', {
    confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => delUser(row.userId)).then(() => {
    ElMessage.success('删除成功')
    if (drawer.open && form.value.userId === row.userId) drawer.open = false
    getList()
  }).catch(() => {})
}

/** 重置密码 */
function handleResetPwd(row) {
  ElMessageBox.prompt(`请输入「${row.userName || form.value.userName}」的新密码`, '重置密码', {
    confirmButtonText: '确定', cancelButtonText: '取消',
    inputPattern: /^.{5,20}$/, inputErrorMessage: '用户密码长度必须介于 5 和 20 之间',
    inputType: 'password'
  }).then(({ value }) => resetUserPwd(row.userId || form.value.userId, value)).then(() => {
    ElMessage.success('修改成功，新密码是：' + value)
  }).catch(() => {})
}

/** 导出 */
function handleExport() {
  download('system/user/export', { ...queryParams }, `user_${new Date().getTime()}.xlsx`)
}

/** 导入模板下载 + 导入（弹窗形式，属于低频操作） */
function handleImport() {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = '.xlsx, .xls'
  input.onchange = () => {
    const file = input.files[0]
    if (!file) return
    const data = new FormData()
    data.append('file', file)
    data.append('updateSupport', '0')
    request({ url: '/system/user/importData', method: 'post', data, headers: { 'Content-Type': 'multipart/form-data', repeatSubmit: false } })
      .then(res => { ElMessageBox.alert(res.msg || '导入完成', '导入结果', { dangerouslyUseHTMLString: true }); getList() })
  }
  input.click()
}

// 命令面板：当前页操作
const pageActions = [
  { label: '新增用户', icon: 'Plus', run: handleAdd },
  { label: '导出当前列表', icon: 'Download', run: handleExport }
]
onActivated(() => command.register(pageActions))
onDeactivated(() => command.clear())
onMounted(() => {
  getList()
  getDeptTree()
  getConfigKey('sys.user.initPassword').then(res => { initPassword.value = res.msg })
  command.register(pageActions)
})
</script>

<style scoped lang="scss">
.filters { display: flex; align-items: center; gap: 6px; margin-bottom: 12px; flex-wrap: wrap; }
.sp { flex: 1; }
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
.range { width: 240px; }

.foot { display: flex; justify-content: space-between; align-items: center; padding: 10px 14px; font-size: 11px; color: var(--yx-text-3); border-top: 1px solid var(--yx-line); }
.pg { justify-content: flex-end; }

/* 行内用户块 */
.who { display: flex; align-items: center; gap: 11px; color: var(--yx-text); }
.who i { width: 28px; height: 28px; border-radius: 7px; background: var(--yx-panel-3); display: grid; place-items: center; font-style: normal; font-size: 11.5px; color: var(--yx-text-2); font-weight: var(--yx-fw-regular); flex: none; }
.who b { display: block; font-weight: var(--yx-fw-medium); font-size: 13px; line-height: 1.25; color: var(--yx-text); }
.who small { display: block; font-weight: var(--yx-fw-regular); font-size: 11px; color: var(--yx-text-3); line-height: 1.25; }

/* 行操作默认隐藏，hover / 选中时显示 */
.rowact { opacity: 0; transition: opacity var(--yx-d-hover); display: inline-flex; }
:deep(.el-table__row:hover) .rowact,
:deep(.el-table__row.current-row) .rowact { opacity: 1; }
:deep(.el-table__row) { cursor: pointer; }
/* 选中行：左侧 2px 竖条 */
:deep(.el-table__row.current-row) > td:first-child { box-shadow: inset 2px 0 0 var(--yx-accent); }
:deep(.el-table__body tr.current-row > td.el-table__cell) { background: var(--yx-panel-2); }

/* 抽屉表单 */
.sect { margin-bottom: 20px; }
.sect > .lbl { margin-bottom: 10px; }
.row2 { display: grid; grid-template-columns: 1fr 1fr; gap: 0 12px; }
.grow { min-width: 0; }
.switchrow { display: flex; align-items: center; justify-content: space-between; padding: 9px 11px; border: 1px solid var(--yx-line); border-radius: var(--yx-r-s); margin-bottom: 10px; }
.switchrow span { font-size: 12.5px; color: var(--yx-text-2); }
.btn.full { width: 100%; justify-content: center; }
</style>
