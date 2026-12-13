import http from './http'

export const clazzApi = {
  page: (params) => http.get('/clazzs', { params }),
  all: () => http.get('/clazzs/list'),
  detail: (id) => http.get(`/clazzs/${id}`),
  create: (data) => http.post('/clazzs', data),
  update: (data) => http.put('/clazzs', data),
  remove: (id) => http.delete(`/clazzs/${id}`),
}
