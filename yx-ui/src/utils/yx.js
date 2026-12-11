/** 登录状态过期时是否正在弹窗，避免多个 401 重复提示 */
export const relogin = { show: false }

/** 登录后要跳回的地址：只允许站内路径，防止 redirect 被构造成外部地址（如 //evil.com） */
export function safeRedirect(url, fallback = '/') {
  if (typeof url !== 'string' || !/^\/(?![/\\])/.test(url)) return fallback
  return url
}

/** 把 params 拼成 url 的查询串（同名key以逗号连接，与后端绑定一致） */
export function tansParams(params) {
  let result = ''
  for (const propName of Object.keys(params || {})) {
    const value = params[propName]
    if (value === undefined || value === null || value === '') continue
    const key = encodeURIComponent(propName)
    const val = Array.isArray(value)
      ? value.map(v => encodeURIComponent(v)).join(',')
      : encodeURIComponent(value)
    result += `${key}=${val}&`
  }
  return result ? result.slice(0, -1) : result
}

/** 下载返回的是否是真正的文件（非文件时后端会返回 JSON 错误信息） */
export async function blobValidate(data) {
  try {
    const text = await data.text()
    const json = JSON.parse(text)
    return json.code === 200
  } catch (e) {
    return true
  }
}

export function isExternal(path) {
  return /^(https?:|mailto:|tel:)/.test(path || '')
}

/** 空值转空串（拼 url 用，避免出现字符串 "null"） */
export function parseStrEmpty(str) {
  if (!str || str === 'undefined' || str === 'null') return ''
  return str
}

/** 把日期范围加到查询参数的 params[beginTime] / params[endTime]（与后端 Binder 一致） */
export function addDateRange(params, dateRange, propName) {
  const search = { ...params }
  if (dateRange && dateRange.length === 2) {
    const name = propName || 'Time'
    search.params = typeof search.params === 'object' && search.params !== null && !Array.isArray(search.params) ? search.params : {}
    search.params['begin' + name] = dateRange[0]
    search.params['end' + name] = dateRange[1]
  }
  return search
}

/** 时间格式化：{y}-{m}-{d} {h}:{i}:{s} */
export function parseTime(time, pattern) {
  if (time === undefined || time === null || time === '') return ''
  const format = pattern || '{y}-{m}-{d} {h}:{i}:{s}'
  let date
  if (typeof time === 'object') {
    date = time
  } else {
    if ((typeof time === 'string') && (/^[0-9]+$/.test(time))) {
      time = parseInt(time)
    } else if (typeof time === 'string') {
      time = time.replace(new RegExp(/-/gm), '/').replace('T', ' ').replace(new RegExp(/\.[\d]{3}/gm), '')
    }
    date = new Date(time)
  }
  const formatObj = {
    y: date.getFullYear(),
    m: date.getMonth() + 1,
    d: date.getDate(),
    h: date.getHours(),
    i: date.getMinutes(),
    s: date.getSeconds(),
    a: date.getDay()
  }
  const timeStr = format.replace(/{(y|m|d|h|i|s|a)+}/g, (result, key) => {
    const value = formatObj[key]
    let v
    if (key === 'a') return ['一', '二', '三', '四', '五', '六', '日'][value - 1]
    if (result.length > 0 && value < 10) {
      v = '0' + value
    } else {
      v = value
    }
    return v || '0'
  })
  return timeStr
}

/**
 * 扁平数组转树结构（与 RuoYi handleTree 口径一致）
 * @param data 扁平数组
 * @param id 主键字段
 * @param parentId 父级字段
 * @param rootValue 顶级节点的 parentId 值
 */
export function handleTree(data, id, parentId, rootValue) {
  const idKey = id || 'id'
  const parentKey = parentId || 'parentId'
  const root = rootValue === undefined ? 0 : rootValue
  const map = {}
  const tree = []
  ;(data || []).forEach(item => { map[item[idKey]] = item })
  ;(data || []).forEach(item => {
    const parent = map[item[parentKey]]
    if (parent) {
      (parent.children || (parent.children = [])).push(item)
    } else if (item[parentKey] === root) {
      tree.push(item)
    }
  })
  return tree
}
