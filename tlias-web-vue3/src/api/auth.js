import http from './http'

export const authApi = {
  // 登录失败由页面内提示，不再弹全局 toast
  login: (data) => http.post('/login', data, { silent: true }),
}
