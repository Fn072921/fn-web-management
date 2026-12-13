import http from './http'

export const deptApi = {
  list: () => http.get('/depts'),
  detail: (id) => http.get(`/depts/${id}`),
  create: (data) => http.post('/depts', data),
  update: (data) => http.put('/depts', data),
  remove: (id) => http.delete('/depts', { params: { id } }),
}
