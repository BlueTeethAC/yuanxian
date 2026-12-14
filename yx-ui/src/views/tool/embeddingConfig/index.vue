<template>
  <div class="yx-embedding-config">
    <div class="page-head">
      <div>
        <h1>向量配置</h1>
        <p>向量模型（Embedding）接入配置，用于知识库文档向量化和语义检索。点击行在右侧编辑。</p>
      </div>
      <div class="btns">
        <button v-hasPermi="['tool:embeddingConfig:add']" class="btn pri" @click="handleAdd">
          <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>
          新增配置
        </button>
      </div>
    </div>

    <!-- 筛选 -->
    <div class="filters">
      <div class="search">
        <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>
        <input v-model="queryParams.configName" placeholder="配置名称" @keyup.enter="handleQuery" />
        <span class="sep" />
        <input v-model="queryParams.modelName" class="mono" placeholder="模型名称" @keyup.enter="handleQuery" />
      </div>
      <button v-for="s in statusChips" :key="s.value" class="chip" :class="{ on: queryParams.status === s.value }" @click="setStatus(s.value)">{{ s.label }}</button>
      <button v-if="hasFilter" class="chip" @click="resetQuery">清除筛选</button>
      <span class="hint">{{ total }} 条</span>
    </div>

    <!-- 列表 -->
    <div class="panel">
      <el-table v-loading="loading" :data="configList" row-key="configId" highlight-current-row @row-click="openRow">
        <el-table-column label="配置" min-width="220">
          <template #default="{ row }">
            <div class="who">
              <i>{{ (row.configName || '?').slice(0, 1).toUpperCase() }}</i>
              <div>
                <b>
                  {{ row.configName }}
                  <span v-if="row.isDefault === 'Y'" class="tag">默认</span>
                </b>
                <small class="mono">{{ row.apiUrl }}</small>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="模型名称" min-width="150">
          <template #default="{ row }"><span class="mono val">{{ row.modelName }}</span></template>
        </el-table-column>
        <el-table-column label="维度" width="90">
          <template #default="{ row }"><span class="mono dim">{{ row.dimension || '默认' }}</span></template>
        </el-table-column>
        <el-table-column label="请求口令" min-width="140">
          <template #default="{ row }"><span class="mono dim">{{ row.apiKey || '未设置' }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }"><span class="st" :class="row.status === '0' ? 'ok' : 'off'">{{ row.status === '0' ? '正常' : '停用' }}</span></template>
        </el-table-column>
        <el-table-column label="创建时间" width="120">
          <template #default="{ row }"><span class="mono">{{ parseTime(row.createTime, '{y}-{m}-{d}') }}</span></template>
        </el-table-column>
        <el-table-column label="" width="40" align="right">
          <template #default="{ row }">
            <span class="rowact" @click.stop>
              <button v-hasPermi="['tool:embeddingConfig:remove']" class="rbtn danger" title="删除" @click="handleDelete(row)">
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
          <div class="lbl">{{ form.configId ? '配置资料' : '配置信息' }}</div>
          <el-form-item label="配置名称" prop="configName">
            <el-input v-model="form.configName" placeholder="如 智谱 Embedding / 本地 Ollama" maxlength="100" />
          </el-form-item>
          <el-form-item label="API 地址" prop="apiUrl">
            <el-input v-model="form.apiUrl" class="mono" placeholder="如 https://open.bigmodel.cn/api/paas/v4" maxlength="255" />
          </el-form-item>
          <el-form-item label="请求口令（API Key）" prop="apiKey">
            <el-input v-model="form.apiKey" type="password" show-password class="mono" :placeholder="form.configId ? '留空表示不修改' : 'sk-...'" maxlength="500" />
          </el-form-item>
          <div class="row2">
            <el-form-item label="模型名称" prop="modelName" class="grow">
              <el-input v-model="form.modelName" class="mono" placeholder="如 embedding-3" maxlength="100" />
            </el-form-item>
            <el-form-item label="向量维度" class="grow">
              <el-input-number v-model="form.dimension" :min="1" :max="8192" controls-position="right" placeholder="留空用模型默认" style="width: 100%" />
            </el-form-item>
          </div>
          <div class="switchrow">
            <span>状态 · {{ form.status === '0' ? '正常' : '停用' }}</span>
            <el-switch v-model="form.status" active-value="0" inactive-value="1" />
          </div>
          <div class="switchrow">
            <span>设为默认配置 · 向量化时默认使用这一份</span>
            <el-switch v-model="form.isDefault" active-value="Y" inactive-value="N" />
          </div>
          <el-form-item label="备注" class="remark-item">
            <el-input v-model="form.remark" placeholder="备注" maxlength="500" />
          </el-form-item>

          <!-- 向量化测试 -->
          <div class="sect test-sect" v-if="form.configId">
            <div class="lbl">向量化测试</div>
            <el-form-item label="测试文本">
              <el-input v-model="testText" placeholder="留空用内置文本「愿现」" maxlength="200" />
            </el-form-item>
            <button v-hasPermi="['tool:embeddingConfig:test']" class="btn" :disabled="testLoading" @click="handleTest">{{ testLoading ? '测试中…' : '测试向量化' }}</button>
            <div v-if="testResult" class="test-result mono">
              维度 {{ testResult.dimension }} · 前 8 位：{{ testResult.head }}
            </div>
          </div>
        </div>
      </el-form>
      <template #footer>
        <button class="btn" @click="drawer.open = false">取消</button>
        <button v-if="form.configId" v-hasPermi="['tool:embeddingConfig:edit']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '保存修改' }}</button>
        <button v-else v-hasPermi="['tool:embeddingConfig:add']" class="btn pri" :disabled="saving" @click="submitForm">{{ saving ? '保存中…' : '创建配置' }}</button>
      </template>
    </YxDrawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listEmbeddingConfig, getEmbeddingConfig, addEmbeddingConfig, updateEmbeddingConfig, delEmbeddingConfig, testEmbeddingConfig } from '@/api/tool/embeddingConfig'
import { parseTime } from '@/utils/yx'
import YxDrawer from '@/components/YxDrawer/index.vue'

defineOptions({ name: 'ToolEmbeddingConfig' })

const loading = ref(false)
const configList = ref([])
const total = ref(0)
const saving = ref(false)
const testLoading = ref(false)
const testText = ref('')
const testResult = ref(null)
const formRef = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 20, configName: '', modelName: '', status: '' })

const drawer = reactive({ open: false, title: '', subtitle: '', initial: '' })
const form = ref({})

const statusChips = [
  { label: '全部状态', value: '' },
  { label: '正常', value: '0' },
  { label: '停用', value: '1' }
]
const hasFilter = computed(() => !!(queryParams.configName || queryParams.modelName || queryParams.status))

const rangeText = computed(() => {
  if (!total.value) return '0 条'
  const start = (queryParams.pageNum - 1) * queryParams.pageSize + 1
  const end = Math.min(queryParams.pageNum * queryParams.pageSize, total.value)
  return `${start}–${end} / ${total.value}`
})

const rules = {
  configName: [{ required: true, message: '配置名称不能为空', trigger: 'blur' }],
  apiUrl: [{ required: true, message: 'API 地址不能为空', trigger: 'blur' }],
  modelName: [{ required: true, message: '模型名称不能为空', trigger: 'blur' }]
}

function getList() {
  loading.value = true
  listEmbeddingConfig(queryParams).then(res => {
    configList.value = res.rows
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
  queryParams.configName = ''
  queryParams.modelName = ''
  queryParams.status = ''
  handleQuery()
}

function openRow(row) {
  getEmbeddingConfig(row.configId).then(res => {
    const data = res.data
    // 口令是打码值，编辑时清空；留空提交表示不修改
    data.apiKey = ''
    form.value = data
    testResult.value = null
    drawer.title = data.configName
    drawer.subtitle = `${data.modelName} · 创建于 ${parseTime(data.createTime, '{y}-{m}-{d}')}`
    drawer.initial = (data.configName || '?').slice(0, 1)
    drawer.open = true
    nextTick(() => formRef.value?.clearValidate())
  })
}

function handleAdd() {
  form.value = { configId: undefined, configName: '', apiUrl: '', apiKey: '', modelName: '', dimension: undefined, isDefault: 'N', status: '0', remark: '' }
  testResult.value = null
  drawer.title = '新增配置'
  drawer.subtitle = '填写向量模型服务的接入信息'
  drawer.initial = '+'
  drawer.open = true
  nextTick(() => formRef.value?.clearValidate())
}

function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    saving.value = true
    const isEdit = !!form.value.configId
    const req = isEdit ? updateEmbeddingConfig(form.value) : addEmbeddingConfig(form.value)
    req.then(() => {
      ElMessage.success(isEdit ? '修改成功' : '新增成功')
      saving.value = false
      drawer.open = false
      getList()
    }).catch(() => { saving.value = false })
  })
}

function handleTest() {
  testLoading.value = true
  testEmbeddingConfig(form.value.configId, testText.value).then(res => {
    testResult.value = res.data
    testLoading.value = false
  }).catch(() => { testLoading.value = false })
}

function handleDelete(row) {
  ElMessageBox.confirm(`是否确认删除配置「${row.configName}」？`, '删除配置', {
    confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
  }).then(() => delEmbeddingConfig(row.configId)).then(() => {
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
  padding: 0 10px; height: 32px; width: 340px; background: var(--yx-bg); color: var(--yx-text-3); transition: box-shadow var(--yx-d-hover);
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
.who b { display: flex; align-items: center; gap: 6px; font-weight: var(--yx-fw-medium); font-size: 13px; line-height: 1.25; color: var(--yx-text); }
.who small { display: block; font-size: 11px; color: var(--yx-text-3); line-height: 1.25; }
.tag { font-size: 10.5px; font-weight: var(--yx-fw-regular); color: var(--yx-accent); border: 1px solid var(--yx-accent); border-radius: 4px; padding: 0 4px; line-height: 1.4; }
.val { font-size: 12.5px; color: var(--yx-text-2); }
.dim { color: var(--yx-text-3); }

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
.switchrow { display: flex; align-items: center; justify-content: space-between; padding: 6px 11px; border: 1px solid var(--yx-line); border-radius: var(--yx-r-s); margin-bottom: 14px; }
.switchrow span { font-size: 12.5px; color: var(--yx-text-2); }
.remark-item { margin-top: 4px; }
.test-sect { margin-top: 8px; padding-top: 14px; border-top: 1px dashed var(--yx-line); }
.test-result { margin-top: 10px; padding: 8px 10px; font-size: 11.5px; color: var(--yx-text-2); background: var(--yx-panel-2); border-radius: var(--yx-r-s); word-break: break-all; }
</style>
