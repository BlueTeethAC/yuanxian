import request from '@/utils/request'

// 查询 AI 配置列表
export function listAiConfig(query) {
  return request({ url: '/tool/aiConfig/list', method: 'get', params: query })
}

// 查询 AI 配置详细
export function getAiConfig(configId) {
  return request({ url: '/tool/aiConfig/' + configId, method: 'get' })
}

// 新增 AI 配置
export function addAiConfig(data) {
  return request({ url: '/tool/aiConfig', method: 'post', data })
}

// 修改 AI 配置
export function updateAiConfig(data) {
  return request({ url: '/tool/aiConfig', method: 'put', data })
}

// 删除 AI 配置
export function delAiConfig(configId) {
  return request({ url: '/tool/aiConfig/' + configId, method: 'delete' })
}
