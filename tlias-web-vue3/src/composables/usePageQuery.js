import { computed } from 'vue'
import { keepPreviousData, useQuery } from '@tanstack/vue-query'

/**
 * 统一的列表查询：分页参数 + 条件参数合成 queryKey，
 * 翻页时用 keepPreviousData 保持上一页数据，避免表格闪烁。
 */
export function usePageQuery({ key, params, fetcher }) {
  const query = useQuery({
    queryKey: computed(() => [key, params.value]),
    queryFn: () => fetcher(params.value),
    placeholderData: keepPreviousData,
  })

  const rows = computed(() => query.data.value?.rows ?? [])
  const total = computed(() => Number(query.data.value?.total ?? 0))
  const loading = computed(() => query.isFetching.value)

  return { query, rows, total, loading }
}

/** 去掉空值，避免把 null/'' 传给后端 */
export function compactParams(source) {
  return Object.fromEntries(
    Object.entries(source).filter(([, value]) => {
      if (value === null || value === undefined || value === '') return false
      if (Array.isArray(value) && value.length === 0) return false
      return true
    }),
  )
}
