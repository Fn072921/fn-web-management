import http from './http'

export const empApi = {
  page: (params) => http.get('/emps', { params }),
  detail: (id) => http.get(`/emps/${id}`),
  all: () => http.get('/emps/list'),
  create: (data) => http.post('/emps', data),
  update: (data) => http.put('/emps', data),
  remove: (ids) => http.delete('/emps', { params: { ids: ids.join(',') } }),
}
