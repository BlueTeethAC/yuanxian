import request from '@/utils/request'

// 查询向量配置列表
export function listEmbeddingConfig(query) {
  return request({ url: '/tool/embeddingConfig/list', method: 'get', params: query })
}

// 查询向量配置详细
export function getEmbeddingConfig(configId) {
  return request({ url: '/tool/embeddingConfig/' + configId, method: 'get' })
}

// 新增向量配置
export function addEmbeddingConfig(data) {
  return request({ url: '/tool/embeddingConfig', method: 'post', data })
}

// 修改向量配置
export function updateEmbeddingConfig(data) {
  return request({ url: '/tool/embeddingConfig', method: 'put', data })
}

// 删除向量配置
export function delEmbeddingConfig(configId) {
  return request({ url: '/tool/embeddingConfig/' + configId, method: 'delete' })
}

// 向量化测试（configId 为空用默认配置；text 为空用内置文本）
export function testEmbeddingConfig(configId, text) {
  return request({ url: '/tool/embeddingConfig/test', method: 'post', data: { configId, remark: text } })
}
