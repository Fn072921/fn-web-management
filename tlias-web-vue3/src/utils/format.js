import dayjs from 'dayjs'

export const formatDate = (value) => (value ? dayjs(value).format('YYYY-MM-DD') : '—')

export const formatDateTime = (value) => (value ? dayjs(value).format('YYYY-MM-DD HH:mm') : '—')

export const initials = (name) => (name ? String(name).trim().slice(0, 1) : '?')

export const money = (value) =>
  value === null || value === undefined ? '—' : `¥ ${Number(value).toLocaleString('zh-CN')}`
