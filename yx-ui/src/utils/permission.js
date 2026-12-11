import { ElMessage } from 'element-plus'
import useUserStore from '@/store/modules/user'

/**
 * 权限判断，与后端 @ss.hasPermi 口径一致：拥有 *:*:* 或任一命中即通过
 * @param {String[]} value 权限标识列表
 */
export function checkPermi(value) {
  if (value && value instanceof Array && value.length > 0) {
    const permissions = useUserStore().permissions
    const all = '*:*:*'
    return permissions.some(p => all === p || value.includes(p))
  }
  console.error(`need permission! Like checkPermi(['system:user:add','system:user:edit'])`)
  return false
}

/** 角色判断：admin 或任一命中 */
export function checkRole(value) {
  if (value && value instanceof Array && value.length > 0) {
    const roles = useUserStore().roles
    return roles.some(r => 'admin' === r || value.includes(r))
  }
  console.error(`need roles! Like checkRole(['admin','editor'])`)
  return false
}

/** 解析指令绑定值：v-hasPermi="['a:b:c']" */
function parseValue(value) {
  if (typeof value === 'string') {
    try { return eval(value) } catch (e) { return [] }
  }
  return value
}

export const hasPermi = {
  mounted(el, binding) {
    const { value } = binding
    const list = parseValue(value)
    if (list && list instanceof Array && list.length > 0) {
      if (!checkPermi(list)) {
        el.parentNode && el.parentNode.removeChild(el)
      }
    } else {
      throw new Error(`请设置操作权限标签值`)
    }
  }
}

export const hasRole = {
  mounted(el, binding) {
    const { value } = binding
    const list = parseValue(value)
    if (list && list instanceof Array && list.length > 0) {
      if (!checkRole(list)) {
        el.parentNode && el.parentNode.removeChild(el)
      }
    } else {
      throw new Error(`请设置角色权限标签值`)
    }
  }
}
