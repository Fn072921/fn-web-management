import dayjs from 'dayjs'

export const GENDER_MAP = { 1: '男', 2: '女' }
export const GENDER_OPTIONS = [
  { label: '男', value: 1 },
  { label: '女', value: 2 },
]

export const JOB_MAP = { 1: '班主任', 2: '讲师', 3: '学工主管', 4: '教研主管', 5: '咨询师' }
export const JOB_OPTIONS = Object.entries(JOB_MAP).map(([value, label]) => ({
  label,
  value: Number(value),
}))

export const DEGREE_MAP = { 1: '初中', 2: '高中', 3: '大专', 4: '本科', 5: '硕士', 6: '博士' }
export const DEGREE_OPTIONS = Object.entries(DEGREE_MAP).map(([value, label]) => ({
  label,
  value: Number(value),
}))

// 学科编码后端没有字典表，这里集中维护，若数据库使用了别的编码改这里即可
export const SUBJECT_MAP = { 1: 'Java', 2: '前端', 3: '大数据', 4: 'Python', 5: '人工智能' }
export const SUBJECT_OPTIONS = Object.entries(SUBJECT_MAP).map(([value, label]) => ({
  label,
  value: Number(value),
}))

export const COLLEGE_MAP = { 1: '院校生', 0: '社招生' }

export const labelOf = (map, key) => map[key] ?? (key === null || key === undefined ? '—' : '未知')

const JOB_TONES = { 1: 'pill-brand', 2: 'pill-cyan', 3: 'pill-green', 4: 'pill-amber', 5: 'pill-slate' }
export const jobTone = (job) => JOB_TONES[job] || 'pill-slate'

// 列表接口自带 status；下拉用的 /clazzs/list 只返回原始字段，需要前端按日期推算
export const clazzStatus = (beginDate, endDate) => {
  const today = dayjs()
  if (beginDate && today.isBefore(dayjs(beginDate), 'day')) return '未开班'
  if (endDate && today.isAfter(dayjs(endDate), 'day')) return '已结课'
  return '在读中'
}

export const statusTone = (status) => {
  if (status === '在读中') return 'pill-cyan'
  if (status === '未开班') return 'pill-amber'
  return 'pill-slate'
}

const SUBJECT_TONES = { 1: 'pill-brand', 2: 'pill-cyan', 3: 'pill-green', 4: 'pill-amber', 5: 'pill-slate' }
export const subjectTone = (subject) => SUBJECT_TONES[subject] || 'pill-slate'
