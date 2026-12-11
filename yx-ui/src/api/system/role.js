import request from '@/utils/request'

// 查询角色列表
export function listRole(query) {
  return request({ url: '/system/role/list', method: 'get', params: query })
}

// 查询角色详细
export function getRole(roleId) {
  return request({ url: '/system/role/' + roleId, method: 'get' })
}

// 新增角色
export function addRole(data) {
  return request({ url: '/system/role', method: 'post', data })
}

// 修改角色
export function updateRole(data) {
  return request({ url: '/system/role', method: 'put', data })
}

// 修改数据权限
export function dataScope(data) {
  return request({ url: '/system/role/dataScope', method: 'put', data })
}

// 角色状态修改
export function changeRoleStatus(roleId, status) {
  return request({ url: '/system/role/changeStatus', method: 'put', data: { roleId, status } })
}

// 删除角色
export function delRole(roleId) {
  return request({ url: '/system/role/' + roleId, method: 'delete' })
}

// 查询角色已授权的用户列表
export function allocatedList(query) {
  return request({ url: '/system/role/authUser/allocatedList', method: 'get', params: query })
}

// 查询角色未授权的用户列表
export function unallocatedList(query) {
  return request({ url: '/system/role/authUser/unallocatedList', method: 'get', params: query })
}

// 取消授权用户
export function cancelAuthUser(data) {
  return request({ url: '/system/role/authUser/cancel', method: 'put', data })
}

// 批量取消授权
export function cancelAuthUserAll(roleId, userIds) {
  return request({ url: '/system/role/authUser/cancelAll', method: 'put', params: { roleId, userIds: userIds.join(',') } })
}

// 批量授权用户
export function authUserSelectAll(roleId, userIds) {
  return request({ url: '/system/role/authUser/selectAll', method: 'put', params: { roleId, userIds: userIds.join(',') } })
}

// 角色部门树（数据权限用）
export function roleDeptTree(roleId) {
  return request({ url: '/system/role/deptTree/' + roleId, method: 'get' })
}
