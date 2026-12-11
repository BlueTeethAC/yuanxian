import request from '@/utils/request'

// 查询操作日志列表
export function listOperlog(query) {
  return request({ url: '/monitor/operlog/list', method: 'get', params: query })
}

// 删除操作日志
export function delOperlog(operId) {
  return request({ url: '/monitor/operlog/' + operId, method: 'delete' })
}

// 清空操作日志
export function cleanOperlog() {
  return request({ url: '/monitor/operlog/clean', method: 'delete' })
}

// 查询登录日志列表
export function listLogininfor(query) {
  return request({ url: '/monitor/logininfor/list', method: 'get', params: query })
}

// 删除登录日志
export function delLogininfor(infoId) {
  return request({ url: '/monitor/logininfor/' + infoId, method: 'delete' })
}

// 解锁账户
export function unlockLogininfor(userName) {
  return request({ url: '/monitor/logininfor/unlock/' + userName, method: 'get' })
}

// 清空登录日志
export function cleanLogininfor() {
  return request({ url: '/monitor/logininfor/clean', method: 'delete' })
}

// 查询在线用户列表
export function listOnline(query) {
  return request({ url: '/monitor/online/list', method: 'get', params: query })
}

// 强退用户
export function forceLogout(tokenId) {
  return request({ url: '/monitor/online/' + tokenId, method: 'delete' })
}
