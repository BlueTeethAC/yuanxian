import axios from 'axios'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import useUserStore from '@/store/modules/user'
import { getToken } from '@/utils/auth'
import { tansParams, blobValidate, relogin } from '@/utils/yx'
import { saveAs } from 'file-saver'

axios.defaults.headers['Content-Type'] = 'application/json;charset=utf-8'

const service = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 10000
})

// 请求拦截器
service.interceptors.request.use(config => {
  const headers = config.headers || {}
  // headers.isToken === false 表示不带 token（登录、验证码）
  const withToken = headers.isToken !== false
  // headers.repeatSubmit === false 表示不做重复提交校验
  const checkRepeat = headers.repeatSubmit !== false
  if (withToken && getToken()) {
    config.headers['Authorization'] = 'Bearer ' + getToken()
  }
  // get 请求把 params 拼到 url 上
  if (config.method === 'get' && config.params) {
    let url = config.url + '?' + tansParams(config.params)
    url = url.endsWith('?') ? url.slice(0, -1) : url
    config.params = {}
    config.url = url
  }
  // post / put 防重复提交（1 秒内同地址同内容视为重复）
  if (checkRepeat && (config.method === 'post' || config.method === 'put')) {
    const requestObj = {
      url: config.url,
      // 密码为 RSA 加密，每次密文不同，比较时排除，否则无法识别重复提交
      data: typeof config.data === 'object' ? JSON.stringify(config.data, (k, v) => (k === 'password' ? undefined : v)) : config.data,
      time: new Date().getTime()
    }
    const sessionObj = JSON.parse(sessionStorage.getItem('yx-repeat') || 'null')
    if (!sessionObj) {
      sessionStorage.setItem('yx-repeat', JSON.stringify(requestObj))
    } else {
      const interval = 1000
      const isRepeat = sessionObj.data === requestObj.data
        && requestObj.time - sessionObj.time < interval
        && sessionObj.url === requestObj.url
      if (isRepeat) {
        const message = '数据正在处理，请勿重复提交'
        console.warn(`[${requestObj.url}]: ${message}`)
        return Promise.reject(new Error(message))
      }
      sessionStorage.setItem('yx-repeat', JSON.stringify(requestObj))
    }
  }
  return config
}, error => {
  console.log(error)
  return Promise.reject(error)
})

// 响应拦截器
service.interceptors.response.use(res => {
  const code = res.data.code || 200
  const msg = res.data.msg || '系统未知错误'
  // 二进制数据直接返回
  if (res.request.responseType === 'blob' || res.request.responseType === 'arraybuffer') {
    return res.data
  }
  if (code === 401) {
    if (!relogin.show) {
      relogin.show = true
      ElMessageBox.confirm('登录状态已过期，您可以继续留在该页面，或者重新登录', '系统提示', {
        confirmButtonText: '重新登录',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        relogin.show = false
        useUserStore().logOut().then(() => {
          // 回登录页，并在重新登录后回到当前页面
          location.href = '/login?redirect=' + encodeURIComponent(location.pathname + location.search)
        })
      }).catch(() => {
        relogin.show = false
      })
    }
    return Promise.reject('无效的会话，或者会话已过期，请重新登录。')
  } else if (code === 500) {
    ElMessage({ message: msg, type: 'error' })
    return Promise.reject(new Error(msg))
  } else if (code === 601) {
    ElMessage({ message: msg, type: 'warning' })
    return Promise.reject('error')
  } else if (code !== 200) {
    ElNotification({ title: msg, type: 'error' })
    return Promise.reject('error')
  } else {
    return res.data
  }
}, error => {
  console.log('err' + error)
  let { message } = error
  if (message === 'Network Error') {
    message = '后端接口连接异常'
  } else if (message.includes('timeout')) {
    message = '系统接口请求超时'
  } else if (message.includes('Request failed with status code')) {
    message = '系统接口' + message.substr(message.length - 3) + '异常'
  }
  ElMessage({ message, type: 'error', duration: 5 * 1000 })
  return Promise.reject(error)
})

/** 通用下载：以表单方式提交，拿到文件流后保存 */
export function download(url, params, filename, config) {
  return service.post(url, params, {
    transformRequest: [(params) => tansParams(params)],
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    responseType: 'blob',
    ...config
  }).then(async (data) => {
    const isFile = await blobValidate(data)
    if (isFile) {
      saveAs(new Blob([data]), filename)
    } else {
      const resText = await data.text()
      const rspObj = JSON.parse(resText)
      ElMessage.error(rspObj.msg || '下载文件出现错误')
    }
  }).catch((r) => {
    console.error(r)
    ElMessage.error('下载文件出现错误，请联系管理员！')
  })
}

export default service
