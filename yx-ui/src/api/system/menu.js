import request from '@/utils/request'

// 查询菜单列表（扁平数组）
export function listMenu(query) {
  return request({ url: '/system/menu/list', method: 'get', params: query })
}

// 查询菜单详细
export function getMenu(menuId) {
  return request({ url: '/system/menu/' + menuId, method: 'get' })
}

// 查询菜单下拉树结构
export function menuTreeselect() {
  return request({ url: '/system/menu/treeselect', method: 'get' })
}

// 加载对应角色菜单列表树（menus + checkedKeys）
export function roleMenuTreeselect(roleId) {
  return request({ url: '/system/menu/roleMenuTreeselect/' + roleId, method: 'get' })
}

// 新增菜单
export function addMenu(data) {
  return request({ url: '/system/menu', method: 'post', data })
}

// 修改菜单
export function updateMenu(data) {
  return request({ url: '/system/menu', method: 'put', data })
}

// 删除菜单
export function delMenu(menuId) {
  return request({ url: '/system/menu/' + menuId, method: 'delete' })
}
