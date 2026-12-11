<template>
  <div class="yx-menu">
    <div class="page-head">
      <div>
        <h1>菜单管理</h1>
        <p>目录、菜单与按钮权限。点击行在右侧编辑。</p>
      </div>
      <div class="btns">
        <button v-hasPermi="['system:menu:add']" class="btn pri" @click="handleAdd">
          <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>
          新增菜单
        </button>
      </div>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <div class="search">
        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>
        <input v-model="queryParams.menuName" placeholder="菜单名称" @keyup.enter="handleQuery" />
      </div>
      <button v-for="s in statusChips" :key="s.value" class="chip" :class="{ on: queryParams.status === s.value }" @click="setStatus(s.value)">{{ s.label }}</button>
      <button v-if="hasFilter" class="chip" @click="resetQuery">清除筛选</button>
    </div>

    <!-- 列表（树形表格） -->
    <div class="panel">
      <el-table
        v-loading="loading"
        :data="menuList"
        row-key="menuId"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        default-expand-all
        @row-click="openRow"
      >
        <el-table-column label="菜单名称" min-width="220">
          <template #default="{ row }">
            <div class="mname" :class="{ dim: row.status === '1' }">
              <el-icon v-if="row.icon && row.icon !== '#'" class="mic"><component :is="iconName(row.icon)" /></el-icon>
              <span>{{ row.menuName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="90">
          <template #default="{ row }"><span class="pill">{{ typeText(row.menuType) }}</span></template>
        </el-table-column>
        <el-table-column label="排序" width="70" prop="orderNum" />
        <el-table-column label="路由地址 / 权限标识" min-width="200">
          <template #default="{ row }"><span class="mono perms">{{ row.menuType === 'F' ? row.perms : (row.path || '-') }}</span></template>
        </el-table-column>
        <el-table-column label="组件路径" min-width="180">
          <template #default="{ row }"><span class="mono perms">{{ row.component || '-' }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }"><span class="st" :class="row.status === '0' ? 'ok' : 'off'">{{ statusText(row.status) }}</span></template>
        </el-table-column>
        <el-table-column label="" width="40" align="right">
          <template #default="{ row }">
            <span class="rowact" @click.stop>
              <button v-hasPermi="['system:menu:remove']" class="rbtn danger" title="删除" @click="handleDelete(row)">
                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"><path d="M5 7h14M10 7V5h4v2M7 7l1 13h8l1-13"/></svg>
              </button>
            </span>
          </template>
        </el-table-column>
      </el-table>
      <div class="foot">
        <span class="mono">共 {{ menuCount }} 个节点</span>
        <span class="dim">树形结构，全部展开</span>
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
          <div class="lblbar">
            <div class="lbl">菜单类型</div>
            <YxSegment v-model="form.menuType" :options="typeOptions" @update:modelValue="onTypeChange" />
          </div>
          <div class="row2">
            <el-form-item label="上级菜单" class="grow">
              <el-tree-select
                v-model="form.parentId"
                :data="menuOptions"
                :props="{ label: 'menuName', children: 'children' }"
                node-key="menuId"
                check-strictly
                default-expand-all
                placeholder="选择上级菜单"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="显示排序" prop="orderNum" class="grow">
              <el-input-number v-model="form.orderNum" :min="0" controls-position="right" style="width: 100%" />
            </el-form-item>
          </div>
          <div class="row2">
            <el-form-item label="菜单图标" class="grow">
              <el-select v-model="form.icon" clearable placeholder="选择图标" style="width: 100%">
                <el-option v-for="ic in iconOptions" :key="ic" :label="ic" :value="ic">
                  <span class="icopt"><el-icon><component :is="iconName(ic)" /></el-icon>{{ ic }}</span>
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="显示状态" class="grow">
              <div class="switchrow">
                <span>{{ form.visible === '0' ? '显示' : '隐藏' }}</span>
                <el-switch v-model="form.visible" active-value="0" inactive-value="1" />
              </div>
            </el-form-item>
          </div>
        </div>

        <div class="sect">
          <div class="lbl">{{ form.menuType === 'F' ? '按钮信息' : '路由信息' }}</div>
          <el-form-item v-if="form.menuType !== 'F'" label="路由地址" prop="path">
            <el-input v-model="form.path" placeholder="如 system" />
          </el-form-item>
          <el-form-item label="菜单名称" prop="menuName">
            <el-input v-model="form.menuName" placeholder="菜单名称" maxlength="50" />
          </el-form-item>
          <div v-if="form.menuType !== 'F'" class="row2">
            <el-form-item label="组件路径" class="grow">
              <el-input v-model="form.component" class="mono" placeholder="如 system/user/index" />
            </el-form-item>
            <el-form-item label="路由参数" class="grow">
              <el-input v-model="form.query" class="mono" placeholder="可空" />
            </el-form-item>
          </div>
          <el-form-item v-if="form.menuType === 'C'" label="是否外链">
            <div class="switchrow">
              <span>{{ form.isFrame === '0' ? '是' : '否' }}</span>
              <el-switch v-model="form.isFrame" active-value="0" inactive-value="1" />
            </div>
          </el-form-item>
          <el-form-item v-if="form.menuType === 'F'" label="权限字符" prop="perms">
            <el-input v-model="form.perms" class="mono" placeholder="如 system:user:list" />
          </el-form-item>
        </div>

        <div v-if="form.menuType !== 'F'" class="sect">
          <div class="lbl">其他</div>
          <div class="switchrow">
            <span>菜单状态 · {{ form.status === '0' ? '正常' : '停用' }}</span>
            <el-switch v-model="form.status" active-value="0" inactive-value="1" />
          </div>
        </div>
      </el-form>
      <template #footer>
        <button class="btn" @click="drawer.open = false">取消</button>
        <button v-if="form.menuId" v-hasPermi="['system:menu:edit']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '保存修改' }}</button>
        <button v-else v-hasPermi="['system:menu:add']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '创建菜单' }}</button>
      </template>
    </YxDrawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listMenu, getMenu, addMenu, updateMenu, delMenu, menuTreeselect } from '@/api/system/menu'
import { useDict } from '@/store/modules/dict'
import { handleTree } from '@/utils/yx'
import YxDrawer from '@/components/YxDrawer/index.vue'
import YxSegment from '@/components/YxSegment/index.vue'

defineOptions({ name: 'SystemMenu' })

const { yx_show_hide } = useDict('yx_show_hide')

const loading = ref(false)
const menuList = ref([])
const menuCount = ref(0)
const menuOptions = ref([])
const saving = ref(false)
const formRef = ref(null)

const queryParams = reactive({ menuName: '', status: '' })

const drawer = reactive({ open: false, title: '', subtitle: '', initial: '' })
const form = ref({})

/** 菜单类型 */
const typeOptions = [
  { label: '目录', value: 'M' },
  { label: '菜单', value: 'C' },
  { label: '按钮', value: 'F' }
]
const typeText = t => ({ M: '目录', C: '菜单', F: '按钮' })[t] || t

const statusChips = computed(() => [{ label: '全部状态', value: '' }, ...(yx_show_hide.value || []).map(d => ({ label: d.dictLabel, value: d.dictValue }))])
const statusText = s => (yx_show_hide.value || []).find(d => d.dictValue === s)?.dictLabel || (s === '0' ? '显示' : '隐藏')
const hasFilter = computed(() => !!(queryParams.menuName || queryParams.status))

/** 后端图标名（RuoYi 约定）→ Element Plus 图标组件名 */
const iconMap = {
  system: 'Tools', user: 'User', peoples: 'UserFilled', 'tree-table': 'Grid', tree: 'Share',
  post: 'Postcard', dict: 'Collection', config: 'Setting', notice: 'Bell', form: 'Document',
  log: 'Document', logininfor: 'Key', online: 'Monitor', job: 'Timer', druid: 'DataLine', server: 'Cpu',
  cache: 'Coin', redis: 'Coin', list: 'List', build: 'Brush', code: 'Code', swagger: 'Link',
  sse: 'Connection', email: 'Message', table: 'Grid', date: 'Calendar', time: 'Clock',
  edit: 'Edit', message: 'ChatDotRound', password: 'Lock', search: 'Search', guide: 'Compass',
  dashboard: 'Odometer', monitor: 'DataAnalysis', chart: 'TrendCharts', validCode: 'CircleCheck',
  checkbox: 'Select', radio: 'Checked', input: 'Edit', cascader: 'Connection', color: 'Brush',
  'number-range': 'Sort', rate: 'Star', slider: 'Operation', switch: 'Switch',
  textarea: 'Tickets', upload: 'Upload', 'file-upload': 'UploadFilled'
}
const iconOptions = Object.keys(iconMap)
const iconName = name => iconMap[name] || 'Menu'

const rules = {
  menuName: [{ required: true, message: '菜单名称不能为空', trigger: 'blur' }],
  orderNum: [{ required: true, message: '显示排序不能为空', trigger: 'blur' }]
}

function getList() {
  loading.value = true
  listMenu(queryParams).then(res => {
    menuList.value = handleTree(res.data, 'menuId', 'parentId', 0)
    menuCount.value = (res.data || []).length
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
  queryParams.menuName = ''
  queryParams.status = ''
  getList()
}

/** 上级菜单下拉树（treeselect 返回 id/label 结构，这里映射成 menuId/menuName） */
function loadMenuOptions(excludeId) {
  menuTreeselect().then(res => {
    let tree = res.data || []
    if (excludeId) tree = filterSelf(tree, excludeId)
    menuOptions.value = tree.map(n => ({ ...n, menuName: n.label, menuId: n.id }))
  })
}

/** 编辑时把自己从上级选项里去掉（不能挂到自己子树下） */
function filterSelf(nodes, id) {
  return (nodes || []).filter(n => n.id !== id).map(n => ({ ...n, children: filterSelf(n.children, id) }))
}

/** 打开行 */
function openRow(row) {
  getMenu(row.menuId).then(res => {
    form.value = res.data
    drawer.title = res.data.menuName
    drawer.subtitle = `${typeText(res.data.menuType)} · #${res.data.menuId}`
    drawer.initial = (res.data.menuName || '?').slice(0, 1)
    drawer.open = true
    nextTick(() => formRef.value?.clearValidate())
    loadMenuOptions(res.data.menuId)
  })
}

/** 新增 */
function handleAdd() {
  form.value = {
    menuId: undefined, parentId: 0, menuName: '', menuType: 'C', orderNum: 0,
    icon: '#', path: '', component: '', query: '', isFrame: '1', visible: '0', status: '0', perms: ''
  }
  drawer.title = '新增菜单'
  drawer.subtitle = '目录 / 菜单 / 按钮权限'
  drawer.initial = '+'
  drawer.open = true
  nextTick(() => formRef.value?.clearValidate())
  loadMenuOptions()
}

function onTypeChange() {
  formRef.value?.clearValidate()
}

/** 提交 */
function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    saving.value = true
    const isEdit = !!form.value.menuId
    const req = isEdit ? updateMenu(form.value) : addMenu(form.value)
    req.then(() => {
      ElMessage.success(isEdit ? '修改成功' : '新增成功')
      saving.value = false
      drawer.open = false
      getList()
    }).catch(() => { saving.value = false })
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(`是否确认删除菜单「${row.menuName}」？`, '删除菜单', {
    confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => delMenu(row.menuId)).then(() => {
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

.mname { display: inline-flex; align-items: center; gap: 8px; vertical-align: middle; color: var(--yx-text); font-size: 13px; }
.mname.dim { opacity: 0.55; }
.mic { font-size: 15px; color: var(--yx-text-3); }
.perms { font-size: 11.5px; color: var(--yx-text-2); }
.icopt { display: flex; align-items: center; gap: 8px; }

.rowact { opacity: 0; transition: opacity var(--yx-d-hover); display: inline-flex; }
:deep(.el-table__row:hover) .rowact { opacity: 1; }
:deep(.el-table__row) { cursor: pointer; }

.sect { margin-bottom: 20px; }
.sect > .lbl { margin-bottom: 10px; }
.row2 { display: grid; grid-template-columns: 1fr 1fr; gap: 0 12px; }
.grow { min-width: 0; }
.lblbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.lblbar .seg { width: 200px; }
.switchrow { display: flex; align-items: center; justify-content: space-between; padding: 6px 11px; border: 1px solid var(--yx-line); border-radius: var(--yx-r-s); }
.switchrow span { font-size: 12.5px; color: var(--yx-text-2); }
</style>
