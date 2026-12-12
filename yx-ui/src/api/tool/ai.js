import { getToken } from '@/utils/auth'
import { relogin } from '@/utils/yx'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

/**
 * AI 对话接口
 * 会话管理、状态查询走统一的 request；流式对话需要边收边读，用 fetch 实现，
 * 请求头、token、登录失效的处理口径与 request.js 保持一致。
 */

// AI 是否可用
export function getAiStatus() {
  return request({ url: '/ai/status', method: 'get' })
}

// 当前用户的会话列表
export function listConversations() {
  return request({ url: '/ai/conversation/list', method: 'get' })
}

// 会话详情（含消息）
export function getConversation(conversationId) {
  return request({ url: '/ai/conversation/' + conversationId, method: 'get' })
}

// 新建会话
export function addConversation(data) {
  return request({ url: '/ai/conversation', method: 'post', data })
}

// 重命名会话
export function renameConversation(conversationId, conversationName) {
  return request({ url: '/ai/conversation', method: 'put', data: { conversationId, conversationName } })
}

// 删除会话
export function delConversation(conversationId) {
  return request({ url: '/ai/conversation/' + conversationId, method: 'delete' })
}

/**
 * 流式对话（会话模式：消息自动落库）
 * @param {Object} data { message: 本次提问, configId: 使用的配置, conversationId: 会话（为空则自动新建）, regenerate: 是否重新生成 }
 * @param {Object} handlers
 *   onMeta(meta)      会话信息 { conversationId }
 *   onMessage(text)   增量文本
 *   onError(msg)      错误信息
 *   onDone()          结束（无论成功、失败、中止）
 * @returns {Function} 中止函数
 */
export function streamChat(data, { onMeta, onMessage, onError, onDone }) {
  const controller = new AbortController()
  const base = import.meta.env.VITE_APP_BASE_API || ''

  let settled = false
  const finish = () => {
    if (settled) return
    settled = true
    onDone && onDone()
  }

  ;(async () => {
    try {
      const res = await fetch(`${base}/ai/conversation/stream`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: 'Bearer ' + getToken()
        },
        body: JSON.stringify(data),
        signal: controller.signal
      })
      // 业务错误、登录失效：后端返回 JSON（登录失效为 HTTP 200 + code:401），读出来统一处理
      if ((res.headers.get('content-type') || '').includes('application/json')) {
        const body = await res.json()
        throw new Error(body.msg || '对话请求失败')
      }
      if (!res.ok) {
        throw new Error('对话请求失败（HTTP ' + res.status + '）')
      }
      const reader = res.body.getReader()
      const decoder = new TextDecoder('utf-8')
      let buffer = ''
      for (;;) {
        const { done, value } = await reader.read()
        if (done) break
        buffer += decoder.decode(value, { stream: true })
        // SSE 以空行分隔事件，逐段解析
        const parts = buffer.split('\n\n')
        buffer = parts.pop()
        for (const part of parts) {
          const event = parseSse(part)
          if (!event) continue
          if (event.event === 'end') {
            finish()
            return
          }
          if (event.event === 'error') {
            onError && onError(event.data || '对话请求失败')
          } else if (event.event === 'meta') {
            onMeta && onMeta(safeJson(event.data))
          } else if (event.event === 'message' && event.data) {
            onMessage && onMessage(event.data)
          }
        }
      }
      finish()
    } catch (e) {
      if (e.name === 'AbortError') {
        finish()
        return
      }
      const msg = e?.message || '对话请求失败'
      if (/过期|认证失败|无法访问系统资源/.test(msg)) {
        // 登录失效：与 request.js 的处理口径一致
        if (!relogin.show) {
          relogin.show = true
          ElMessageBox.confirm('登录状态已过期，请重新登录', '系统提示', {
            confirmButtonText: '重新登录',
            cancelButtonText: '取消',
            type: 'warning'
          }).then(() => {
            location.href = '/login?redirect=' + encodeURIComponent('/ai-chat')
          }).catch(() => {}).finally(() => { relogin.show = false })
        }
      } else {
        onError && onError(msg)
      }
      finish()
    }
  })()

  return () => controller.abort()
}

function safeJson(text) {
  try { return JSON.parse(text) } catch (e) { return {} }
}

/**
 * 解析一段 SSE 文本：{ event, data }
 * 同一事件内的多行 data 按规范用换行拼接（模型输出换行时后端即为此格式）
 */
function parseSse(part) {
  const datas = []
  let event = ''
  part.split('\n').forEach(line => {
    if (line.startsWith('event:')) {
      event = line.slice(6).trim()
    } else if (line.startsWith('data:')) {
      datas.push(line.slice(5).replace(/^ /, ''))
    }
  })
  if (!event && !datas.length) return null
  return { event, data: datas.join('\n') }
}
