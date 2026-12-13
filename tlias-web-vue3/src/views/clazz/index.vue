<script setup>
import { computed, h, reactive, ref } from 'vue'
import { useDialog, useMessage } from 'naive-ui'
import { useQueryClient } from '@tanstack/vue-query'
import AppIcon from '@/components/icons/AppIcon.vue'
import PageHeader from '@/components/PageHeader.vue'
import ClazzDialog from './ClazzDialog.vue'
import { clazzApi } from '@/api/clazz'
import { SUBJECT_MAP, labelOf, statusTone, subjectTone } from '@/constants/dict'
import { compactParams, usePageQuery } from '@/composables/usePageQuery'
import { formatDate } from '@/utils/format'

const message = useMessage()
const dialog = useDialog()
const queryClient = useQueryClient()

const filters = reactive({ name: '', range: null })
const page = ref(1)
const pageSize = ref(10)

const params = computed(() =>
  compactParams({
    page: page.value,
    pageSize: pageSize.value,
    name: filters.name.trim(),
    begin: filters.range?.[0],
    end: filters.range?.[1],
  }),
)

const { query, rows, total, loading } = usePageQuery({
  key: 'clazzs',
  params,
  fetcher: clazzApi.page,
})

function doSearch() {
  if (page.value !== 1) page.value = 1
  else query.refetch()
}

function resetFilters() {
  filters.name = ''
  filters.range = null
  page.value = 1
  query.refetch()
}

const dialogOpen = ref(false)
const editingId = ref(null)

function openCreate() {
  editingId.value = null
  dialogOpen.value = true
}

function openEdit(row) {
  editingId.value = row.id
  dialogOpen.value = true
}

function confirmRemove(row) {
  dialog.warning({
    title: '删除班级',
    content: `确认删除班级「${row.name}」？班级下仍有学员时无法删除。`,
    positiveText: '删除',
    negativeText: '取消',
    onPositiveClick: () => {
      clazzApi
        .remove(row.id)
        .then(() => {
          message.success('班级已删除')
          queryClient.invalidateQueries({ queryKey: ['clazzs'] })
        })
        .catch(() => {})
    },
  })
}

const columns = [
  {
    title: '班级',
    key: 'name',
    minWidth: 220,
    render: (row) =>
      h('div', { class: 'flex items-center gap-3' }, [
        h('span', { class: 'dept-badge' }, (row.name || '?').slice(0, 1)),
        h('div', { class: 'min-w-0' }, [
          h('div', { class: 'truncate font-medium' }, row.name || '—'),
          h('div', { class: 'truncate text-[11.5px] text-ink-3' }, row.room || '教室待定'),
        ]),
      ]),
  },
  {
    title: '班主任',
    key: 'masterName',
    width: 120,
    render: (row) => h('span', { class: 'text-ink-2' }, row.masterName || '—'),
  },
  {
    title: '学科',
    key: 'subject',
    width: 110,
    render: (row) => h('span', { class: `pill ${subjectTone(row.subject)}` }, labelOf(SUBJECT_MAP, row.subject)),
  },
  {
    title: '开课时间',
    key: 'beginDate',
    width: 118,
    render: (row) => h('span', { class: 'num text-ink-2' }, formatDate(row.beginDate)),
  },
  {
    title: '结课时间',
    key: 'endDate',
    width: 118,
    render: (row) => h('span', { class: 'num text-ink-2' }, formatDate(row.endDate)),
  },
  {
    title: '状态',
    key: 'status',
    width: 100,
    render: (row) => h('span', { class: `pill ${statusTone(row.status)}` }, row.status || '—'),
  },
  {
    title: '',
    key: 'actions',
    width: 168,
    align: 'right',
    fixed: 'right',
    render: (row) =>
      h('div', { class: 'flex justify-end gap-1' }, [
        h('button', { class: 'row-btn', onClick: () => openEdit(row) }, [
          h(AppIcon, { name: 'edit', size: 14 }),
          '编辑',
        ]),
        h('button', { class: 'row-btn danger', onClick: () => confirmRemove(row) }, [
          h(AppIcon, { name: 'trash', size: 14 }),
          '删除',
        ]),
      ]),
  },
]
</script>

<template>
  <div>
    <PageHeader title="班级管理" subtitle="维护开班计划、班主任与学科信息；结课时间用于按周期筛选。">
      <template #actions>
        <n-button type="primary" @click="openCreate">
          <template #icon><AppIcon name="plus" :size="15" /></template>
          新增班级
        </n-button>
      </template>
    </PageHeader>

    <div class="card mt-5 p-5">
      <div class="flex flex-wrap items-end gap-3">
        <n-input
          v-model:value="filters.name"
          placeholder="班级名称"
          clearable
          style="width: 220px"
          @keyup.enter="doSearch"
        >
          <template #prefix><AppIcon name="search" :size="15" class="text-ink-3" /></template>
        </n-input>

        <n-date-picker
          v-model:formatted-value="filters.range"
          type="daterange"
          value-format="yyyy-MM-dd"
          placeholder="结课时间区间"
          clearable
          style="width: 260px"
        />

        <div class="flex items-center gap-2">
          <n-button type="primary" @click="doSearch">查询</n-button>
          <n-button quaternary @click="resetFilters">重置</n-button>
        </div>

        <span class="ml-auto text-[12px] text-ink-3">共 <span class="num font-medium text-ink-2">{{ total }}</span> 个班级</span>
      </div>

      <div class="mt-4 border-t pt-1" :style="{ borderColor: 'var(--line)' }">
        <n-data-table
          :columns="columns"
          :data="rows"
          :loading="loading"
          :bordered="false"
          :row-key="(row) => row.id"
          :scroll-x="1000"
        >
          <template #empty>
            <div class="py-12 text-center">
              <p class="text-[13px] text-ink-2">没有匹配的班级</p>
              <p class="mt-1 text-[12px] text-ink-3">调整筛选条件，或新建一个班级</p>
            </div>
          </template>
        </n-data-table>
      </div>

      <div class="mt-4 flex flex-wrap items-center justify-between gap-3">
        <span class="text-[12px] text-ink-3">共 <span class="num font-medium text-ink-2">{{ total }}</span> 条记录</span>
        <n-pagination
          v-model:page="page"
          v-model:page-size="pageSize"
          :item-count="total"
          :page-sizes="[10, 20, 50]"
          show-size-picker
          :page-slot="7"
        />
      </div>
    </div>

    <ClazzDialog v-model:show="dialogOpen" :clazz-id="editingId" @saved="query.refetch()" />
  </div>
</template>
