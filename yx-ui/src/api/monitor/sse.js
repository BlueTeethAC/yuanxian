import request from '@/utils/request'

// 查询在线连接
export function listSseOnline() {
  return request({ url: '/sse/online', method: 'get' })
}

// 向指定用户推送消息
export function pushSseMessage(userId, message) {
  return request({ url: '/sse/push/' + userId, method: 'post', params: { message } })
}

// 广播消息
export function broadcastSse(message) {
  return request({ url: '/sse/broadcast', method: 'post', params: { message } })
}
