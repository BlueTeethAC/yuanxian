import request from '@/utils/request'

// 查询生成表列表
export function listTable(query) {
  return request({ url: '/tool/gen/list', method: 'get', params: query })
}

// 查询表详细信息
export function getGenTable(tableId) {
  return request({ url: '/tool/gen/' + tableId, method: 'get' })
}

// 查询数据库列表
export function listDbTable(query) {
  return request({ url: '/tool/gen/db/list', method: 'get', params: query })
}

// 查询数据表字段列表
export function listTableColumn(tableId) {
  return request({ url: '/tool/gen/column/' + tableId, method: 'get' })
}

// 导入表
export function importTable(tables) {
  return request({ url: '/tool/gen/importTable', method: 'post', params: { tables: tables.join(',') } })
}

// 修改保存代码生成信息
export function updateGenTable(data) {
  return request({ url: '/tool/gen', method: 'put', data })
}

// 删除表数据
export function delTable(tableIds) {
  return request({ url: '/tool/gen/' + tableIds.join(','), method: 'delete' })
}

// 预览代码
export function previewTable(tableId) {
  return request({ url: '/tool/gen/preview/' + tableId, method: 'get' })
}

// 生成代码（下载方式）
export function genCode(tableName) {
  return request({ url: '/tool/gen/genCode/' + tableName, method: 'get' })
}

// 同步数据库
export function synchDb(tableName) {
  return request({ url: '/tool/gen/synchDb/' + tableName, method: 'get' })
}
