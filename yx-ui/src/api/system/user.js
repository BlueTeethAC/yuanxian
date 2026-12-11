import request from '@/utils/request'
import { parseStrEmpty } from '@/utils/yx'

// 查询用户列表
export function listUser(query) {
  return request({ url: '/system/user/list', method: 'get', params: query })
}

// 查询用户详细（不传 userId 时返回空表单，附带岗位、角色选项）
export function getUser(userId) {
  return request({ url: '/system/user/' + parseStrEmpty(userId), method: 'get' })
}

// 新增用户
export function addUser(data) {
  return request({ url: '/system/user', method: 'post', data })
}

// 修改用户
export function updateUser(data) {
  return request({ url: '/system/user', method: 'put', data })
}

// 删除用户
export function delUser(userId) {
  return request({ url: '/system/user/' + userId, method: 'delete' })
}

// 重置密码
export function resetUserPwd(userId, password) {
  return request({ url: '/system/user/resetPwd', method: 'put', data: { userId, password } })
}

// 用户状态修改
export function changeUserStatus(userId, status) {
  return request({ url: '/system/user/changeStatus', method: 'put', data: { userId, status } })
}

// 查询授权角色
export function getAuthRole(userId) {
  return request({ url: '/system/user/authRole/' + userId, method: 'get' })
}

// 保存授权角色
export function updateAuthRole(data) {
  return request({ url: '/system/user/authRole', method: 'put', params: data })
}

// 查询部门下拉树结构
export function deptTreeSelect() {
  return request({ url: '/system/user/deptTree', method: 'get' })
}

// 查询参数键值（如初始密码）
export function getConfigKey(configKey) {
  return request({ url: '/system/config/configKey/' + configKey, method: 'get' })
}
