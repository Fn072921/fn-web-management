import http from './http'

export const uploadApi = {
  upload: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return http.post('/upload', formData)
  },
}
