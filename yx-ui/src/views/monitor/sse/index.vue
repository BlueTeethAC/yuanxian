<template>
  <div class="yx-sse">
    <div class="page-head">
      <div>
        <h1>连接管理</h1>
        <p>当前 SSE 长连接，可向指定用户推送或广播消息。</p>
      </div>
      <div class="btns">
        <button class="btn" @click="getList">刷新</button>
      </div>
    </div>

    <!-- 概览 -->
    <div class="metrics">
      <div class="metric"><span class="lbl">在线连接</span><b class="mono">{{ total }}</b><span>当前活跃的 SSE 通道</span></div>
    </div>

    <!-- 推送操作 -->
    <div class="panel block">
      <div class="bhead"><span class="lbl">消息推送</span></div>
      <div class="pushrow">
        <el-select v-model="pushForm.userId" clearable filterable placeholder="选择用户（留空则广播）" style="width: 220px">
          <el-option v-for="u in userList" :key="u.userId" :label="`${u.userName}（${u.nickName || '-'}）`" :value="u.userId" />
        </el-select>
        <el-input v-model="pushForm.message" placeholder="推送内容" maxlength="500" class="grow" @keyup.enter="handlePush" />
        <button v-hasPermi="['monitor:sse:push']" class="btn pri" :disabled="!pushForm.message" @click="handlePush">推送</button>
      </div>
    </div>

    <!-- 连接列表 -->
    <div class="panel">
      <el-table v-loading="loading" :data="onlineList" row-key="userId">
        <el-table-column label="用户" min-width="180">
          <template #default="{ row }">
            <div class="who">
              <i>{{ (row.userName || '?').slice(0, 1).toUpperCase() }}</i>
              <div>
                <b>{{ row.userName || ('用户 ' + row.userId) }}</b>
                <small class="mono">ID {{ row.userId }}</small>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="连接时间" width="170">
          <template #default="{ row }"><span class="mono small">{{ parseTime(row.connectTime) }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default><span class="st ok">在线</span></template>
        </el-table-column>
        <el-table-column label="" width="60" align="right">
          <template #default="{ row }">
            <span class="rowact" @click.stop>
              <button v-hasPermi="['monitor:sse:push']" class="rbtn" title="推送消息" @click="pushForm.userId = row.userId">
                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M22 2L11 13M22 2l-7 20-4-9-9-4z"/></svg>
              </button>
            </span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listSseOnline, pushSseMessage, broadcastSse } from '@/api/monitor/sse'
import { listUser } from '@/api/system/user'
import { parseTime } from '@/utils/yx'

defineOptions({ name: 'MonitorSse' })

const loading = ref(false)
const onlineList = ref([])
const userList = ref([])
const total = ref(0)
const pushForm = reactive({ userId: undefined, message: '' })

function getList() {
  loading.value = true
  listSseOnline().then(res => {
    onlineList.value = res.users || []
    total.value = res.connections || 0
    loading.value = false
  }).catch(() => { loading.value = false })
}

/** 拉用户选项（供定向推送） */
function getUserList() {
  listUser({ pageNum: 1, pageSize: 100 }).then(res => {
    userList.value = res.rows || []
  })
}

function handlePush() {
  if (!pushForm.message) return
  const req = pushForm.userId ? pushSseMessage(pushForm.userId, pushForm.message) : broadcastSse(pushForm.message)
  req.then(() => {
    ElMessage.success(pushForm.userId ? '已推送' : '已广播')
    pushForm.message = ''
  })
}

onMounted(() => {
  getList()
  getUserList()
})
</script>

<style scoped lang="scss">
.metrics { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; margin-bottom: 14px; }
.block { padding: 16px 18px; margin-bottom: 14px; }
.bhead { margin-bottom: 14px; }
.pushrow { display: flex; gap: 10px; align-items: center; }
.grow { flex: 1; }

.who { display: flex; align-items: center; gap: 11px; }
.who i { width: 28px; height: 28px; border-radius: 7px; background: var(--yx-panel-3); display: grid; place-items: center; font-style: normal; font-size: 11.5px; color: var(--yx-text-2); font-weight: var(--yx-fw-regular); flex: none; }
.who b { display: block; font-weight: var(--yx-fw-medium); font-size: 13px; line-height: 1.25; color: var(--yx-text); }
.who small { display: block; font-size: 11px; color: var(--yx-text-3); line-height: 1.25; }
.small { font-size: 11.5px; }

.rowact { opacity: 0; transition: opacity var(--yx-d-hover); display: inline-flex; }
:deep(.el-table__row:hover) .rowact { opacity: 1; }
</style>
