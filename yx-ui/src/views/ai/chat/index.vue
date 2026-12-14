<template>
  <div class="ai-chat">
    <!-- 顶栏 -->
    <header class="bar">
      <div class="brand">
        <i class="mark">愿</i>
        <b>AI 会话</b>
        <span class="st" :class="status === 'ready' ? 'ok' : (status === 'off' ? 'off' : 'warn')">{{ statusText }}</span>
      </div>

      <div class="acts">
        <button class="ib" title="切换明暗主题" @click="toggleTheme()">
          <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12.8A9 9 0 1 1 11.2 3a7 7 0 0 0 9.8 9.8z"/></svg>
        </button>
        <router-link class="console-link" to="/index" title="返回管理控制台">
          <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="16" rx="2"/><path d="M9 4v16"/></svg>
          <span>控制台</span>
        </router-link>
      </div>
    </header>

    <div class="body">
      <!-- 会话栏 -->
      <aside class="side">
        <button class="new" :disabled="streaming" @click="newChat">
          <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>
          新建会话
        </button>
        <div class="list">
          <div
            v-for="c in conversations"
            :key="c.conversationId"
            class="item"
            :class="{ on: String(c.conversationId) === String(conversationId) }"
            @click="openConversation(c.conversationId)"
          >
            <i class="mark">{{ (c.conversationName || '新').slice(0, 1) }}</i>
            <div class="info">
              <b :title="c.conversationName">{{ c.conversationName || '新会话' }}</b>
              <small class="mono">{{ shortTime(c.updateTime || c.createTime) }}</small>
            </div>
            <span class="ops" @click.stop>
              <button class="op" title="重命名" @click="startRename(c)">
                <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M12 20h9M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4z"/></svg>
              </button>
              <button class="op danger" title="删除" @click="removeConversation(c)">
                <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M5 7h14M10 7V5h4v2M7 7l1 13h8l1-13"/></svg>
              </button>
            </span>
          </div>
          <div v-if="!conversations.length" class="none">还没有会话</div>
        </div>
      </aside>

      <!-- 消息区 + 输入区：右侧整体，与会话栏左右分栏 -->
      <section class="main">
      <main ref="scrollRef" class="feed" @scroll="onScroll">
        <div class="col">
          <!-- 空状态 -->
          <div v-if="!messages.length" class="empty">
            <div class="lbl">开始对话</div>
            <h1>想问点什么？</h1>
            <p>回答会逐字输出，对话会自动保存。Enter 发送，Shift + Enter 换行。</p>
            <div class="sug">
              <button v-for="s in suggestions" :key="s" class="sug-item" :disabled="streaming" @click="send(s)">{{ s }}</button>
            </div>
          </div>

          <!-- 消息列表 -->
          <template v-for="m in messages" :key="m.id">
            <div class="msg" :class="m.role">
              <i v-if="m.role === 'assistant'" class="av">AI</i>
              <div class="stack">
                <div class="who" v-if="m.role === 'assistant'">
                  <span>{{ currentName || 'AI' }}</span>
                </div>
                <div class="bubble">
                  <template v-if="m.role === 'user'">{{ m.content }}</template>
                  <template v-else>
                    <span class="body" v-html="render(m.content)" />
                    <span v-if="m.error" class="err">{{ m.error }}</span>
                    <span v-else-if="m.pending" class="caret" />
                  </template>
                </div>
                <div v-if="m.role === 'assistant' && !m.pending && m.content" class="tools">
                  <button class="tool" title="复制" @click="copy(m.content)">
                    <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><rect x="9" y="9" width="11" height="11" rx="2"/><path d="M5 15V5a2 2 0 0 1 2-2h10"/></svg>
                    {{ copiedId === m.id ? '已复制' : '复制' }}
                  </button>
                </div>
              </div>
              <i v-if="m.role === 'user'" class="av me">{{ userInitial }}</i>
            </div>
          </template>

          <!-- 重新生成：最后一条回答之后 -->
          <div v-if="lastAnswerDone" class="regen">
            <button class="tool" :disabled="streaming" @click="regenerate">
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M3 12a9 9 0 1 0 3-6.7"/><path d="M3 4v5h5"/></svg>
              重新生成
            </button>
          </div>

          <div v-if="streaming" class="typing mono">生成中…</div>
        </div>
      </main>

      <!-- 输入区：只占右侧，与消息列对齐 -->
      <footer class="composer">
        <div class="box" :class="{ busy: streaming }">
          <textarea
            ref="inputRef"
            v-model="draft"
            rows="1"
            :placeholder="status === 'ready' ? '输入消息…' : 'AI 未启用，请先在「AI 配置」中添加并启用配置'"
            :disabled="status !== 'ready'"
            @keydown="onKeydown"
            @input="autoGrow"
          ></textarea>
          <div class="row">
            <label class="pick" title="切换模型">
              <select v-model="configId" :disabled="streaming || !configs.length">
                <option v-if="!configs.length" value="">未配置</option>
                <option v-for="c in configs" :key="c.configId" :value="c.configId">{{ c.configName }} · {{ c.modelName }}</option>
              </select>
            </label>
            <span class="gap" />
            <button v-if="streaming" class="btn stop" @click="stop">
              <svg width="12" height="12" viewBox="0 0 24 24" fill="currentColor"><rect x="6" y="6" width="12" height="12" rx="1.5"/></svg>
              停止
            </button>
            <button v-else class="btn pri send" :disabled="!canSend" @click="send()">
              发送
              <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14M13 6l6 6-6 6"/></svg>
            </button>
          </div>
        </div>
        <div class="note dim">内容由 AI 生成，请注意甄别。</div>
      </footer>
      </section>
    </div>

    <!-- 回到底部 -->
    <button v-show="showJump" class="jump" title="回到底部" @click="scrollBottom(true)">
      <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M6 9l6 6 6-6"/></svg>
    </button>

    <!-- 重命名弹层 -->
    <div v-if="renaming" class="mask" @click.self="renaming = null">
      <form class="dialog" @submit.prevent="confirmRename">
        <div class="lbl">重命名会话</div>
        <input ref="renameRef" v-model="renameName" maxlength="100" placeholder="会话名称">
        <div class="dlg-acts">
          <button type="button" class="btn" @click="renaming = null">取消</button>
          <button type="submit" class="btn pri" :disabled="!renameName.trim()">保存</button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAiStatus, streamChat,
  listConversations, getConversation, renameConversation, delConversation
} from '@/api/tool/ai'
import { listAiConfig } from '@/api/tool/aiConfig'
import useUserStore from '@/store/modules/user'
import { toggleTheme } from '@/utils/theme'

defineOptions({ name: 'AiChat' })

const user = useUserStore()
/** 用户头像：取登录名的首字 */
const userInitial = computed(() => (user.name || '我').slice(0, 1).toUpperCase())

const status = ref('loading')          // loading | ready | off
const configs = ref([])
const configId = ref('')
const currentName = computed(() => {
  const c = configs.value.find(x => String(x.configId) === String(configId.value))
  return c ? c.configName : ''
})

/** 会话 */
const conversations = ref([])
const conversationId = ref('')

/** 消息（当前会话） */
const messages = ref([])              // { id, role, content, pending, error }
const draft = ref('')
const streaming = ref(false)
const copiedId = ref('')
const scrollRef = ref(null)
const inputRef = ref(null)
const showJump = ref(false)
let abort = null
let seq = 0

/** 重命名 */
const renaming = ref(null)
const renameName = ref('')
const renameRef = ref(null)

const suggestions = ['用一句话介绍你自己', '帮我把这段话润色得更简洁', 'Spring Boot 3 和 2 的主要区别有哪些？']

const canSend = computed(() => status.value === 'ready' && !!draft.value.trim() && !streaming.value)
const statusText = computed(() => ({ loading: '连接中', ready: '已就绪', off: '未启用' }[status.value]))
/** 最后一条是已完成的回答：才显示「重新生成」 */
const lastAnswerDone = computed(() => {
  if (streaming.value) return false
  const last = messages.value[messages.value.length - 1]
  return !!last && last.role === 'assistant' && !last.pending && !!last.content
})

/** 极简渲染：转义后还原换行；代码块与行内代码用等宽字体 */
function render(text) {
  const esc = String(text ?? '')
    .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
  return esc
    .replace(/```(\w*)\n([\s\S]*?)```/g, (_, lang, code) =>
      `<pre class="code"><span class="lang">${lang || 'text'}</span>${code}</pre>`)
    .replace(/`([^`\n]+)`/g, '<code>$1</code>')
    .replace(/\n/g, '<br>')
}

function shortTime(value) {
  if (!value) return ''
  const d = new Date(String(value).replace(/-/g, '/'))
  if (isNaN(d.getTime())) return ''
  const now = new Date()
  const pad = n => String(n).padStart(2, '0')
  if (d.toDateString() === now.toDateString()) return `${pad(d.getHours())}:${pad(d.getMinutes())}`
  return `${d.getMonth() + 1}/${d.getDate()}`
}

async function load() {
  status.value = 'loading'
  try {
    const [st, list] = await Promise.all([
      getAiStatus(),
      listAiConfig({ pageNum: 1, pageSize: 100, status: '0' }),
      loadConversations()
    ])
    configs.value = (list.rows || []).filter(c => c.status === '0')
    // 默认选中默认配置；没有默认配置则取第一份
    const def = configs.value.find(c => c.isDefault === 'Y') || configs.value[0]
    configId.value = def ? def.configId : ''
    // 状态接口返回 { code, msg, data }，可用性在 data 里
    status.value = (st.data && configs.value.length) ? 'ready' : 'off'
  } catch (e) {
    status.value = 'off'
  }
}

async function loadConversations() {
  try {
    const res = await listConversations()
    conversations.value = res.data || []
  } catch (e) {
    conversations.value = []
  }
}

/** 打开会话并加载历史消息 */
async function openConversation(id) {
  if (streaming.value) return
  if (String(id) === String(conversationId.value)) return
  conversationId.value = id
  messages.value = []
  syncUrl()
  try {
    const res = await getConversation(id)
    const data = res.data || {}
    messages.value = (data.messages || []).map(m => ({
      id: m.messageId || ++seq, role: m.role, content: m.content, pending: false, error: ''
    }))
    // 该会话上次用的配置：仍可用则沿用
    if (data.configId && configs.value.some(c => String(c.configId) === String(data.configId))) {
      configId.value = data.configId
    }
    scrollBottom(true)
  } catch (e) {
    // 会话不存在或无权访问：回到新会话
    conversationId.value = ''
    syncUrl()
    loadConversations()
  }
}

/** 新建会话：清空当前视图，发第一条消息时由后端自动创建 */
function newChat() {
  if (streaming.value) return
  conversationId.value = ''
  messages.value = []
  syncUrl()
  nextTick(() => inputRef.value?.focus())
}

/** 地址栏带上会话 id，刷新 / 分享后可回到同一会话 */
function syncUrl() {
  const url = conversationId.value ? `/ai-chat?c=${conversationId.value}` : '/ai-chat'
  history.replaceState(null, '', url)
}

function pushUser(text) {
  messages.value.push({ id: ++seq, role: 'user', content: text, pending: false })
}
function pushAssistant() {
  const m = { id: ++seq, role: 'assistant', content: '', pending: true, error: '' }
  messages.value.push(m)
  return messages.value[messages.value.length - 1]
}

/** 发送：text 有值则直接用，否则取输入框 */
function send(text) {
  const content = (typeof text === 'string' ? text : draft.value).trim()
  if (!content || status.value !== 'ready' || streaming.value) return
  draft.value = ''
  autoGrow()
  pushUser(content)
  run({ message: content, conversationId: conversationId.value || undefined })
}

/** 重新生成：让后端删掉最后一条回答后重答 */
function regenerate() {
  if (streaming.value || !conversationId.value) return
  // 界面上先移除旧回答，新回答作为新消息追加
  const last = messages.value[messages.value.length - 1]
  if (last && last.role === 'assistant') messages.value.pop()
  run({ conversationId: conversationId.value, regenerate: true })
}

/** 请求流式回答（会话模式：消息由后端落库） */
function run(payload) {
  const m = pushAssistant()
  streaming.value = true
  scrollBottom(true)
  let got = false
  abort = streamChat(
    { ...payload, configId: configId.value },
    {
      onMeta: meta => {
        // 首次发消息：后端创建了新会话
        if (meta && meta.conversationId && !conversationId.value) {
          conversationId.value = meta.conversationId
          syncUrl()
          loadConversations()
        }
      },
      onMessage: chunk => {
        got = true
        m.error = ''
        m.content += chunk
        scrollBottom()
      },
      onError: msg => {
        m.error = msg
      },
      onDone: () => {
        m.pending = false
        streaming.value = false
        abort = null
        // 连接正常结束但一个字都没收到：当作失败，避免留下空气泡
        if (!got && !m.error) m.error = '没有收到任何内容，请检查模型配置后重试'
        // 刷新会话列表（标题、最近时间）
        loadConversations()
        scrollBottom()
      }
    }
  )
}

function stop() {
  if (abort) abort()
}

async function startRename(c) {
  renaming.value = c
  renameName.value = c.conversationName || ''
  await nextTick()
  renameRef.value?.focus()
}

async function confirmRename() {
  const c = renaming.value
  const name = renameName.value.trim()
  if (!c || !name) return
  try {
    await renameConversation(c.conversationId, name)
    c.conversationName = name
    renaming.value = null
  } catch (e) {
    // 错误提示由拦截器统一处理
  }
}

async function removeConversation(c) {
  try {
    await ElMessageBox.confirm(`是否确认删除会话「${c.conversationName || '新会话'}」？`, '删除会话', {
      confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning', confirmButtonClass: 'el-button--danger'
    })
  } catch (e) {
    return
  }
  try {
    await delConversation(c.conversationId)
    conversations.value = conversations.value.filter(x => String(x.conversationId) !== String(c.conversationId))
    if (String(c.conversationId) === String(conversationId.value)) newChat()
  } catch (e) {
    // 错误提示由拦截器统一处理
  }
}

function onKeydown(e) {
  // Enter 发送；Shift + Enter 换行；输入法正在组词时回车不发送
  if (e.key === 'Enter' && !e.shiftKey && !e.isComposing) {
    e.preventDefault()
    send()
  }
}

function autoGrow() {
  const el = inputRef.value
  if (!el) return
  el.style.height = 'auto'
  el.style.height = Math.min(el.scrollHeight, 180) + 'px'
}

/** 用户没有向上翻看时，才自动跟随到底部 */
function scrollBottom(force) {
  nextTick(() => {
    const el = scrollRef.value
    if (!el) return
    if (force || !showJump.value) el.scrollTop = el.scrollHeight
  })
}
function onScroll() {
  const el = scrollRef.value
  if (!el) return
  showJump.value = el.scrollHeight - el.scrollTop - el.clientHeight > 120
}

async function copy(text) {
  const id = ++seq
  try {
    await navigator.clipboard.writeText(text)
    copiedId.value = id
    setTimeout(() => { if (copiedId.value === id) copiedId.value = '' }, 1500)
  } catch (e) {
    ElMessage.error('复制失败，请手动选择文本')
  }
}

onMounted(async () => {
  await load()
  // 地址栏带会话 id：直接打开该会话
  const id = new URLSearchParams(location.search).get('c')
  if (id) openConversation(id)
  else nextTick(() => inputRef.value?.focus())
})
onBeforeUnmount(() => {
  if (abort) abort()
})
</script>

<style scoped lang="scss">
.ai-chat {
  height: 100vh; display: flex; flex-direction: column; position: relative;
  background: var(--yx-bg); color: var(--yx-text);
}

/* ---------- 顶栏 ---------- */
.bar {
  flex: none; height: 52px; padding: 0 18px;
  display: flex; align-items: center; justify-content: space-between;
  border-bottom: 1px solid var(--yx-line);
}
.brand { display: flex; align-items: center; gap: 10px; }
.brand .mark {
  width: 24px; height: 24px; border-radius: 7px; background: var(--yx-accent);
  color: var(--yx-on-accent); display: grid; place-items: center;
  font-style: normal; font-size: 12px; font-weight: var(--yx-fw-medium);
}
.brand b { font-size: 14px; font-weight: var(--yx-fw-medium); }
.brand .st { margin-left: 6px; font-size: 11.5px; }
.acts { display: flex; align-items: center; gap: 6px; }
.console-link {
  display: inline-flex; align-items: center; gap: 6px; height: 30px; padding: 0 10px;
  border: 1px solid var(--yx-line-2); border-radius: var(--yx-r-s);
  background: transparent; color: var(--yx-text-2); text-decoration: none;
  font-family: inherit; font-size: 12px; cursor: pointer;
  transition: background var(--yx-d-hover), border-color var(--yx-d-hover), color var(--yx-d-hover);
}
.console-link:hover { background: var(--yx-panel-2); border-color: var(--yx-text-3); color: var(--yx-text); }

/* ---------- 主体：会话栏 + 消息区 ---------- */
.body { flex: 1; display: flex; min-height: 0; }

/* 右侧：消息滚动区在上，输入区固定在下 */
.main { flex: 1; min-width: 0; display: flex; flex-direction: column; }

.side {
  flex: none; width: 232px; display: flex; flex-direction: column;
  border-right: 1px solid var(--yx-line); background: var(--yx-panel);
}
.new {
  margin: 12px 12px 8px; height: 34px; border-radius: var(--yx-r-s);
  border: 1px solid var(--yx-line-2); background: transparent; color: var(--yx-text);
  font-family: inherit; font-size: 12.5px; cursor: pointer;
  display: inline-flex; align-items: center; justify-content: center; gap: 7px;
  transition: background var(--yx-d-hover), border-color var(--yx-d-hover);
}
.new:hover { background: var(--yx-panel-2); border-color: var(--yx-text-3); }
.new:disabled { opacity: 0.5; cursor: not-allowed; }
.list { flex: 1; overflow-y: auto; padding: 0 8px 12px; }
.item {
  position: relative; display: flex; align-items: center; gap: 10px;
  padding: 8px 10px; border-radius: var(--yx-r-s); cursor: pointer;
  transition: background var(--yx-d-hover);
}
.item:hover { background: var(--yx-panel-2); }
.item.on { background: var(--yx-panel-3); }
.item.on::before {
  content: ''; position: absolute; left: 0; top: 9px; bottom: 9px; width: 2px;
  border-radius: 1px; background: var(--yx-accent);
}
.item .mark {
  flex: none; width: 26px; height: 26px; border-radius: 7px; display: grid; place-items: center;
  font-style: normal; font-size: 11.5px; color: var(--yx-text-2); background: var(--yx-panel-3);
}
.item.on .mark { background: var(--yx-accent-dim); color: var(--yx-accent); }
.item .info { flex: 1; min-width: 0; }
.item b {
  display: block; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
  font-size: 12.5px; font-weight: var(--yx-fw-regular); color: var(--yx-text);
}
.item small { font-size: 10.5px; color: var(--yx-text-3); }
.item .ops {
  position: absolute; right: 8px; top: 50%; transform: translateY(-50%);
  display: none; gap: 2px; padding: 2px; border-radius: 6px; background: var(--yx-panel-2);
}
.item:hover .ops { display: inline-flex; }
.op {
  width: 22px; height: 22px; border: 0; border-radius: 5px; display: grid; place-items: center;
  background: transparent; color: var(--yx-text-3); cursor: pointer;
  transition: background var(--yx-d-hover), color var(--yx-d-hover);
}
.op:hover { background: var(--yx-panel-3); color: var(--yx-text); }
.op.danger:hover { color: var(--yx-danger); }
.none { padding: 18px 10px; font-size: 12px; color: var(--yx-text-3); text-align: center; }

/* ---------- 消息区 ---------- */
.feed { flex: 1; overflow-y: auto; min-width: 0; }
.col { max-width: 820px; margin: 0 auto; padding: 28px 20px 20px; }

.empty { padding: 12vh 0 0; }
.empty h1 { font-size: 28px; font-weight: var(--yx-fw-medium); letter-spacing: -0.02em; margin: 10px 0 8px; }
.empty p { color: var(--yx-text-2); font-size: 13.5px; margin: 0; }
.sug { display: grid; gap: 8px; margin-top: 28px; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); }
.sug-item {
  text-align: left; padding: 12px 14px; border-radius: var(--yx-r-s);
  border: 1px solid var(--yx-line); background: var(--yx-panel); color: var(--yx-text-2);
  font-family: inherit; font-size: 13px; cursor: pointer;
  transition: background var(--yx-d-hover), border-color var(--yx-d-hover), color var(--yx-d-hover);
}
.sug-item:hover { background: var(--yx-panel-2); border-color: var(--yx-line-2); color: var(--yx-text); }
.sug-item:disabled { opacity: 0.5; cursor: not-allowed; }

.msg { padding: 16px 0; }
.msg + .msg { border-top: 0; }
.who { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; font-size: 12px; color: var(--yx-text-3); }

/* 用户消息：气泡靠右，头像在最右 */
.msg.user { display: flex; justify-content: flex-end; align-items: flex-start; gap: 12px; }
.msg.user .who { display: flex; justify-content: flex-end; }
.msg.user .stack {
  display: block; max-width: min(640px, calc(82% - 42px));
  margin-left: auto; text-align: left;
}
.msg.user .bubble {
  display: inline-block; width: auto; max-width: 100%;
  padding: 10px 14px; border-radius: var(--yx-r-l);
  background: var(--yx-panel-2); color: var(--yx-text); white-space: pre-wrap;
}
.av.me { background: var(--yx-panel-3); color: var(--yx-text-2); }
/* AI 消息：头像在左，正文在右 */
.msg.assistant { display: flex; gap: 12px; }
.msg.assistant .who { display: none; }
.msg.assistant .bubble { flex: 1; min-width: 0; }
.msg.assistant .tools { flex-direction: column; }
.msg.assistant .stack { flex: 1; min-width: 0; }

.av {
  width: 30px; height: 30px; border-radius: 8px; display: grid; place-items: center; flex: none;
  font-style: normal; font-size: 11px; background: var(--yx-accent-dim); color: var(--yx-accent);
}
.bubble { font-size: 14px; line-height: 1.75; }
.body :deep(pre.code) {
  margin: 10px 0; padding: 12px 14px; border-radius: var(--yx-r-s);
  background: var(--yx-panel); border: 1px solid var(--yx-line);
  font-family: var(--yx-mono); font-size: 12.5px; line-height: 1.6; overflow-x: auto; white-space: pre;
}
.body :deep(pre.code .lang) {
  display: block; margin-bottom: 6px; font-size: 10.5px; letter-spacing: 0.09em;
  text-transform: uppercase; color: var(--yx-text-3);
}
.body :deep(code) { font-family: var(--yx-mono); font-size: 0.9em; padding: 1px 5px; border-radius: 4px; background: var(--yx-panel-3); }
.err { display: block; margin-top: 6px; color: var(--yx-danger); font-size: 12.5px; }
.caret {
  display: inline-block; width: 2px; height: 1em; margin-left: 2px; vertical-align: -0.15em;
  background: var(--yx-accent); animation: blink 1s steps(1) infinite;
}
@keyframes blink { 50% { opacity: 0; } }

.tools { display: flex; gap: 4px; margin-top: 8px; opacity: 0; transition: opacity var(--yx-d-hover); }
.msg:hover .tools, .msg:focus-within .tools { opacity: 1; }
.regen { padding: 2px 0 6px; }
.tool {
  display: inline-flex; align-items: center; gap: 5px; height: 24px; padding: 0 8px;
  border: 0; border-radius: 5px; background: transparent; color: var(--yx-text-3);
  font-family: inherit; font-size: 11.5px; cursor: pointer;
  transition: background var(--yx-d-hover), color var(--yx-d-hover);
}
.tool:hover { background: var(--yx-panel-2); color: var(--yx-text); }
.tool:disabled { opacity: 0.5; cursor: not-allowed; }

.typing { padding: 4px 0 12px; font-size: 11px; color: var(--yx-text-3); }

.jump {
  position: absolute; right: 28px; bottom: 150px; width: 32px; height: 32px;
  border-radius: 50%; border: 1px solid var(--yx-line-2); background: var(--yx-panel);
  color: var(--yx-text-2); display: grid; place-items: center; cursor: pointer;
}
.jump:hover { color: var(--yx-text); border-color: var(--yx-text-3); }

/* ---------- 输入区（右侧底部，与消息列同宽） ---------- */
.composer { flex: none; padding: 6px 20px 12px; }
.box {
  max-width: 820px; margin: 0 auto; padding: 10px 12px 8px;
  border: 1px solid var(--yx-line-2); border-radius: var(--yx-r-l); background: var(--yx-panel);
  transition: border-color var(--yx-d-hover);
}
.box:focus-within { border-color: var(--yx-accent); }
.box.busy { border-color: var(--yx-line-2); }
textarea {
  display: block; width: 100%; min-height: 24px; max-height: 180px; resize: none;
  border: 0; outline: none; background: transparent; color: var(--yx-text);
  font-family: inherit; font-size: 14px; line-height: 1.6; padding: 0;
}
textarea::placeholder { color: var(--yx-text-3); }
textarea:disabled { cursor: not-allowed; }
.row { display: flex; align-items: center; gap: 8px; margin-top: 6px; }
.pick select {
  height: 28px; padding: 0 8px; border-radius: var(--yx-r-s);
  border: 1px solid transparent; background: var(--yx-panel-2); color: var(--yx-text-2);
  font-family: inherit; font-size: 12px; outline: none; cursor: pointer;
  transition: background var(--yx-d-hover), border-color var(--yx-d-hover);
}
.pick select:hover { background: var(--yx-panel-3); }
.pick select:focus { border-color: var(--yx-accent); }
.pick select:disabled { opacity: 0.5; cursor: not-allowed; }
.gap { flex: 1; }
.send { height: 30px; padding: 0 14px; }
.stop { height: 30px; padding: 0 12px; }
.note { max-width: 820px; margin: 8px auto 0; text-align: center; font-size: 11px; }

/* ---------- 重命名弹层 ---------- */
.mask {
  position: fixed; inset: 0; z-index: 20; display: grid; place-items: center;
  background: var(--yx-overlay);
}
.dialog {
  width: 360px; padding: 18px; border-radius: var(--yx-r-l);
  border: 1px solid var(--yx-line-2); background: var(--yx-panel);
}
.dialog input {
  width: 100%; margin-top: 10px; height: 34px; padding: 0 10px;
  border: 1px solid var(--yx-line-2); border-radius: var(--yx-r-s); background: var(--yx-bg);
  color: var(--yx-text); font-family: inherit; font-size: 13px; outline: none;
}
.dialog input:focus { border-color: var(--yx-accent); }
.dlg-acts { display: flex; justify-content: flex-end; gap: 8px; margin-top: 14px; }

@media (max-width: 760px) {
  .side { width: 64px; }
  .item .info, .item .ops, .new { display: none; }
}
</style>
