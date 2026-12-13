import http from './http'

export const studentApi = {
  page: (params) => http.get('/students', { params }),
  detail: (id) => http.get(`/students/${id}`),
  create: (data) => http.post('/students', data),
  update: (data) => http.put('/students', data),
  // 学员批量删除走路径参数：/students/1,2,3
  remove: (ids) => http.delete(`/students/${ids.join(',')}`),
  violation: (id, score) => http.put(`/students/violation/${id}/${score}`),
}
