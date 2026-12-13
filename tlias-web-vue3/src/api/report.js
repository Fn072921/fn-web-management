import http from './http'

export const reportApi = {
  empJobData: () => http.get('/report/empJobData'),
  empGenderData: () => http.get('/report/empGenderData'),
  studentCountData: () => http.get('/report/studentCountData'),
  studentDegreeData: () => http.get('/report/studentDegreeData'),
}
