<script setup>
import { computed, h, reactive, ref } from 'vue'
import { useDialog, useMessage } from 'naive-ui'
import { useQueryClient } from '@tanstack/vue-query'
import AppIcon from '@/components/icons/AppIcon.vue'
import EmpAvatar from '@/components/EmpAvatar.vue'
import PageHeader from '@/components/PageHeader.vue'
import EmpDrawer from './EmpDrawer.vue'
import { empApi } from '@/api/emp'
import { GENDER_MAP, GENDER_OPTIONS, JOB_MAP, jobTone, labelOf } from '@/constants/dict'
import { compactParams, usePageQuery } from '@/composables/usePageQuery'
import { formatDate, money } from '@/utils/format'

const message = useMessage()
const dialog = useDialog()
const queryClient = useQueryClient()

const filters = reactive({ name: '', gender: null, range: null })
const page = ref(1)
const pageSize = ref(10)
const checkedKeys = ref([])

const params = computed(() =>
  compactParams({
    page: page.value,
    pageSize: pageSize.value,
    name: filters.name.trim(),
    gender: filters.gender,
    begin: filters.range?.[0],
    end: filters.range?.[1],
  }),
)

const { query, rows, total, loading } = usePageQuery({
  key: 'emps',
  params,
  fetcher: empApi.page,
})

function doSearch() {
  if (page.value !== 1) page.value = 1
  else query.refetch()
}

function resetFilters() {
  filters.name = ''
  filters.gender = null
  filters.range = null
  page.value = 1
  query.refetch()
}

const drawerOpen = ref(false)
const editingId = ref(null)

function openCreate() {
  editingId.value = null
  drawerOpen.value = true
}

function openEdit(row) {
  editingId.value = row.id
  drawerOpen.value = true
}

function removeByIds(ids, label) {
  dialog.warning({
    title: '删除员工',
    content: label,
    positiveText: '删除',
    negativeText: '取消',
    onPositiveClick: () => {
      empApi
        .remove(ids)
        .then(() => {
          message.success('删除成功')
          checkedKeys.value = []
          queryClient.invalidateQueries({ queryKey: ['emps'] })
        })
        .catch(() => {})
    },
  })
}

function confirmRemove(row) {
  removeByIds([row.id], `确认删除员工「${row.name}」？其工作经历也会一并删除。`)
}

function confirmBatchRemove() {
  if (!checkedKeys.value.length) return
  removeByIds(checkedKeys.value, `确认删除选中的 ${checkedKeys.value.length} 位员工？`)
}

function onCheckedChange(keys) {
  checkedKeys.value = keys
}

const columns = [
  { type: 'selection', width: 46 },
  {
    title: '员工',
    key: 'name',
    minWidth: 190,
    render: (row) =>
      h('div', { class: 'flex items-center gap-3' }, [
        h(EmpAvatar, { name: row.name, image: row.image, size: 36 }),
        h('div', { class: 'min-w-0' }, [
          h('div', { class: 'truncate font-medium' }, row.name || '—'),
          h('div', { class: 'truncate text-[11.5px] text-ink-3' }, row.username ? `@${row.username}` : '—'),
        ]),
      ]),
  },
  {
    title: '性别',
    key: 'gender',
    width: 80,
    render: (row) => h('span', { class: 'text-ink-2' }, labelOf(GENDER_MAP, row.gender)),
  },
  {
    title: '手机号',
    key: 'phone',
    width: 130,
    render: (row) => h('span', { class: 'num text-ink-2' }, row.phone || '—'),
  },
  {
    title: '职位',
    key: 'job',
    width: 110,
    render: (row) => h('span', { class: `pill ${jobTone(row.job)}` }, labelOf(JOB_MAP, row.job)),
  },
  {
    title: '薪资',
    key: 'salary',
    width: 120,
    align: 'right',
    render: (row) => h('span', { class: 'num text-ink-2' }, money(row.salary)),
  },
  {
    title: '部门',
    key: 'deptName',
    width: 120,
    render: (row) => h('span', { class: 'text-ink-2' }, row.deptName || '—'),
  },
  {
    title: '入职日期',
    key: 'entryDate',
    width: 120,
    render: (row) => h('span', { class: 'num text-ink-2' }, formatDate(row.entryDate)),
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
    <PageHeader title="员工管理" subtitle="按姓名、性别与入职时间检索员工，支持批量删除与工作经历维护。">
      <template #actions>
        <n-button @click="openCreate">
          <template #icon><AppIcon name="plus" :size="15" /></template>
          新增员工
        </n-button>
      </template>
    </PageHeader>

    <div class="card mt-5 p-5">
      <div class="flex flex-wrap items-end gap-3">
        <n-input
          v-model:value="filters.name"
          placeholder="员工姓名"
          clearable
          style="width: 190px"
          @keyup.enter="doSearch"
        >
          <template #prefix><AppIcon name="search" :size="15" class="text-ink-3" /></template>
        </n-input>

        <n-select
          v-model:value="filters.gender"
          :options="GENDER_OPTIONS"
          placeholder="性别"
          clearable
          style="width: 120px"
        />

        <n-date-picker
          v-model:formatted-value="filters.range"
          type="daterange"
          value-format="yyyy-MM-dd"
          placeholder="入职时间区间"
          clearable
          style="width: 260px"
        />

        <div class="flex items-center gap-2">
          <n-button type="primary" @click="doSearch">查询</n-button>
          <n-button quaternary @click="resetFilters">重置</n-button>
        </div>

        <div class="ml-auto flex items-center gap-2">
          <n-button secondary type="error" :disabled="!checkedKeys.length" @click="confirmBatchRemove">
            <template #icon><AppIcon name="trash" :size="14" /></template>
            批量删除{{ checkedKeys.length ? `(${checkedKeys.length})` : '' }}
          </n-button>
        </div>
      </div>

      <div class="mt-4 border-t pt-1" :style="{ borderColor: 'var(--line)' }">
        <n-data-table
          :columns="columns"
          :data="rows"
          :loading="loading"
          :bordered="false"
          :row-key="(row) => row.id"
          :checked-row-keys="checkedKeys"
          :scroll-x="1100"
          @update:checked-row-keys="onCheckedChange"
        >
          <template #empty>
            <div class="py-12 text-center">
              <p class="text-[13px] text-ink-2">没有匹配的员工</p>
              <p class="mt-1 text-[12px] text-ink-3">调整筛选条件，或新增一位员工</p>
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

    <EmpDrawer v-model:show="drawerOpen" :emp-id="editingId" @saved="query.refetch()" />
  </div>
</template>
