import request from '@/utils/request'
import { encrypt } from '@/utils/jsencrypt'

// 登录（密码 RSA 加密）
export function login(username, password, code, uuid) {
  const data = {
    username,
    password: encrypt(password),
    code,
    uuid
  }
  return request({
    url: '/login',
    headers: { isToken: false },
    method: 'post',
    data
  })
}

// 注册
export function register(data) {
  return request({
    url: '/register',
    headers: { isToken: false },
    method: 'post',
    data
  })
}

// 获取用户详细信息
export function getInfo() {
  return request({ url: '/getInfo', method: 'get' })
}

// 退出
export function logout() {
  return request({ url: '/logout', method: 'post' })
}

// 获取验证码
export function getCodeImg() {
  return request({
    url: '/captchaImage',
    headers: { isToken: false },
    method: 'get',
    timeout: 20000
  })
}
