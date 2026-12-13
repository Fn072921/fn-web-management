<script setup>
import { computed, h, reactive, ref } from 'vue'
import { useDialog, useMessage } from 'naive-ui'
import { useQuery, useQueryClient } from '@tanstack/vue-query'
import AppIcon from '@/components/icons/AppIcon.vue'
import PageHeader from '@/components/PageHeader.vue'
import StudentDialog from './StudentDialog.vue'
import { clazzApi } from '@/api/clazz'
import { studentApi } from '@/api/student'
import { DEGREE_MAP, DEGREE_OPTIONS, GENDER_MAP, labelOf } from '@/constants/dict'
import { compactParams, usePageQuery } from '@/composables/usePageQuery'
import { initials } from '@/utils/format'

const message = useMessage()
const dialog = useDialog()
const queryClient = useQueryClient()

const filters = reactive({ name: '', degree: null, clazzId: null })
const page = ref(1)
const pageSize = ref(10)
const checkedKeys = ref([])

const params = computed(() =>
  compactParams({
    page: page.value,
    pageSize: pageSize.value,
    name: filters.name.trim(),
    degree: filters.degree,
    clazzId: filters.clazzId,
  }),
)

const { query, rows, total, loading } = usePageQuery({
  key: 'students',
  params,
  fetcher: studentApi.page,
})

const clazzQuery = useQuery({ queryKey: ['clazzs', 'all'], queryFn: clazzApi.all })
const clazzOptions = computed(() =>
  (clazzQuery.data.value || []).map((item) => ({ label: item.name, value: item.id })),
)

function doSearch() {
  if (page.value !== 1) page.value = 1
  else query.refetch()
}

function resetFilters() {
  filters.name = ''
  filters.degree = null
  filters.clazzId = null
  page.value = 1
  query.refetch()
}

function onCheckedChange(keys) {
  checkedKeys.value = keys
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

function removeByIds(ids, content) {
  dialog.warning({
    title: '删除学员',
    content,
    positiveText: '删除',
    negativeText: '取消',
    onPositiveClick: () => {
      studentApi
        .remove(ids)
        .then(() => {
          message.success('删除成功')
          checkedKeys.value = []
          queryClient.invalidateQueries({ queryKey: ['students'] })
          queryClient.invalidateQueries({ queryKey: ['report'] })
        })
        .catch(() => {})
    },
  })
}

function confirmRemove(row) {
  removeByIds([row.id], `确认删除学员「${row.name}」？该操作不可恢复。`)
}

function confirmBatchRemove() {
  if (!checkedKeys.value.length) return
  removeByIds(checkedKeys.value, `确认删除选中的 ${checkedKeys.value.length} 位学员？`)
}

/* ---------------- 违纪处理 ---------------- */
const violation = reactive({ show: false, row: null, score: 2 })

function openViolation(row) {
  violation.row = row
  violation.score = 2
  violation.show = true
}

async function submitViolation() {
  if (!violation.row) return
  if (!violation.score || violation.score <= 0) {
    message.warning('扣分需要大于 0')
    return
  }
  try {
    await studentApi.violation(violation.row.id, violation.score)
    message.success('违纪记录已登记')
    violation.show = false
    queryClient.invalidateQueries({ queryKey: ['students'] })
  } catch {
    // 统一提示
  }
}

const columns = [
  { type: 'selection', width: 46 },
  {
    title: '学员',
    key: 'name',
    minWidth: 180,
    render: (row) =>
      h('div', { class: 'flex items-center gap-3' }, [
        h('span', { class: 'avatar-chip' }, initials(row.name)),
        h('div', { class: 'min-w-0' }, [
          h('div', { class: 'truncate font-medium' }, row.name || '—'),
          h('div', { class: 'truncate text-[11.5px] text-ink-3' }, row.no ? `学号 ${row.no}` : '未设置学号'),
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
    title: '学历',
    key: 'degree',
    width: 100,
    render: (row) => h('span', { class: 'pill pill-slate' }, labelOf(DEGREE_MAP, row.degree)),
  },
  {
    title: '班级',
    key: 'clazzName',
    width: 150,
    render: (row) => h('span', { class: 'text-ink-2' }, row.clazzName || '—'),
  },
  {
    title: '违纪情况',
    key: 'violation',
    width: 170,
    render: (row) => {
      const count = Number(row.violationCount ?? 0)
      const score = Number(row.violationScore ?? 0)
      const ratio = Math.min(score, 20) / 20
      return h('div', { class: 'min-w-[120px]' }, [
        h('div', { class: 'flex items-center gap-2 text-[12px]' }, [
          h('span', { class: count ? 'text-rose-500' : 'text-ink-3' }, `${count} 次`),
          h('span', { class: 'text-ink-3' }, `· 扣 ${score} 分`),
        ]),
        h(
          'div',
          { class: 'mt-1.5 h-1 w-full overflow-hidden rounded-full', style: 'background: var(--line)' },
          [
            h('div', {
              class: 'h-full rounded-full',
              style: {
                width: `${ratio * 100}%`,
                background: 'linear-gradient(90deg,#f43f5e,#fb7185)',
              },
            }),
          ],
        ),
      ])
    },
  },
  {
    title: '',
    key: 'actions',
    width: 214,
    align: 'right',
    fixed: 'right',
    render: (row) =>
      h('div', { class: 'flex justify-end gap-1' }, [
        h('button', { class: 'row-btn', onClick: () => openEdit(row) }, [
          h(AppIcon, { name: 'edit', size: 14 }),
          '编辑',
        ]),
        h('button', { class: 'row-btn', onClick: () => openViolation(row) }, [
          h(AppIcon, { name: 'shield', size: 14 }),
          '违纪',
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
    <PageHeader title="学生管理" subtitle="学员档案、班级归属与违纪扣分记录，违纪扣分累加后可在列表直接看到。">
      <template #actions>
        <n-button type="primary" @click="openCreate">
          <template #icon><AppIcon name="plus" :size="15" /></template>
          新增学员
        </n-button>
      </template>
    </PageHeader>

    <div class="card mt-5 p-5">
      <div class="flex flex-wrap items-end gap-3">
        <n-input
          v-model:value="filters.name"
          placeholder="学员姓名"
          clearable
          style="width: 180px"
          @keyup.enter="doSearch"
        >
          <template #prefix><AppIcon name="search" :size="15" class="text-ink-3" /></template>
        </n-input>

        <n-select
          v-model:value="filters.degree"
          :options="DEGREE_OPTIONS"
          placeholder="学历"
          clearable
          style="width: 120px"
        />

        <n-select
          v-model:value="filters.clazzId"
          :options="clazzOptions"
          placeholder="所属班级"
          clearable
          filterable
          style="width: 200px"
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
          :scroll-x="1160"
          @update:checked-row-keys="onCheckedChange"
        >
          <template #empty>
            <div class="py-12 text-center">
              <p class="text-[13px] text-ink-2">没有匹配的学员</p>
              <p class="mt-1 text-[12px] text-ink-3">调整筛选条件，或新增一位学员</p>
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

    <StudentDialog v-model:show="drawerOpen" :student-id="editingId" @saved="query.refetch()" />

    <!-- 违纪处理 -->
    <n-modal v-model:show="violation.show" preset="card" title="违纪处理" style="width: 420px">
      <div v-if="violation.row" class="space-y-4">
        <div class="card-muted flex items-center gap-3 p-3">
          <span class="avatar-chip">{{ initials(violation.row.name) }}</span>
          <div>
            <p class="text-[13px] font-medium">{{ violation.row.name }}</p>
            <p class="mt-0.5 text-[11.5px] text-ink-3">
              当前违纪 {{ violation.row.violationCount ?? 0 }} 次 · 已扣 {{ violation.row.violationScore ?? 0 }} 分
            </p>
          </div>
        </div>
        <n-form-item label="本次扣分" :show-feedback="false">
          <n-input-number v-model:value="violation.score" :min="1" :max="20" class="w-full" />
        </n-form-item>
        <p class="text-[11.5px] text-ink-3">提交后违纪次数 +1，扣分在原基础上累加。</p>
      </div>

      <template #footer>
        <div class="flex justify-end gap-2">
          <n-button @click="violation.show = false">取消</n-button>
          <n-button type="error" @click="submitViolation">确认登记</n-button>
        </div>
      </template>
    </n-modal>
  </div>
</template>
