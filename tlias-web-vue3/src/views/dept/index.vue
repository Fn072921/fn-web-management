<script setup>
import { computed, h, reactive, ref } from 'vue'
import { useDialog, useMessage } from 'naive-ui'
import { useMutation, useQuery, useQueryClient } from '@tanstack/vue-query'
import AppIcon from '@/components/icons/AppIcon.vue'
import PageHeader from '@/components/PageHeader.vue'
import { deptApi } from '@/api/dept'
import { formatDateTime } from '@/utils/format'

const message = useMessage()
const dialog = useDialog()
const queryClient = useQueryClient()

const keyword = ref('')
const deptsQuery = useQuery({ queryKey: ['depts'], queryFn: deptApi.list })
const depts = computed(() => deptsQuery.data.value || [])
const filtered = computed(() => {
  const key = keyword.value.trim()
  return key ? depts.value.filter((item) => item.name?.includes(key)) : depts.value
})

const showModal = ref(false)
const saving = ref(false)
const form = reactive({ id: null, name: '' })

function openCreate() {
  form.id = null
  form.name = ''
  showModal.value = true
}

function openEdit(row) {
  form.id = row.id
  form.name = row.name
  showModal.value = true
}

const saveMutation = useMutation({
  mutationFn: (payload) => (payload.id ? deptApi.update(payload) : deptApi.create(payload)),
  onSuccess: () => {
    message.success('部门信息已保存')
    showModal.value = false
    queryClient.invalidateQueries({ queryKey: ['depts'] })
  },
  onSettled: () => {
    saving.value = false
  },
})

function submit() {
  if (!form.name.trim()) {
    message.warning('请输入部门名称')
    return
  }
  saving.value = true
  saveMutation.mutate({ id: form.id, name: form.name.trim() })
}

function confirmRemove(row) {
  dialog.warning({
    title: '删除部门',
    content: `删除「${row.name}」后不可恢复，确认继续？`,
    positiveText: '删除',
    negativeText: '取消',
    onPositiveClick: () => {
      deptApi
        .remove(row.id)
        .then(() => {
          message.success('部门已删除')
          queryClient.invalidateQueries({ queryKey: ['depts'] })
        })
        .catch(() => {})
    },
  })
}

const columns = [
  {
    title: '部门名称',
    key: 'name',
    minWidth: 300,
    render: (row) =>
      h('div', { class: 'flex items-center gap-3' }, [
        h('span', { class: 'dept-badge' }, (row.name || '?').slice(0, 1)),
        h('span', { class: 'font-medium' }, row.name || '—'),
      ]),
  },
  {
    title: '创建时间',
    key: 'createTime',
    width: 200,
    render: (row) => h('span', { class: 'text-ink-2' }, formatDateTime(row.createTime)),
  },
  {
    title: '最后更新',
    key: 'updateTime',
    width: 200,
    render: (row) => h('span', { class: 'text-ink-2' }, formatDateTime(row.updateTime)),
  },
  {
    title: '',
    key: 'actions',
    width: 168,
    align: 'right',
    render: (row) =>
      h('div', { class: 'flex justify-end gap-1' }, [
        h(
          'button',
          { class: 'row-btn', onClick: () => openEdit(row) },
          [h(AppIcon, { name: 'edit', size: 14 }), '编辑'],
        ),
        h(
          'button',
          { class: 'row-btn danger', onClick: () => confirmRemove(row) },
          [h(AppIcon, { name: 'trash', size: 14 }), '删除'],
        ),
      ]),
  },
]
</script>

<template>
  <div>
    <PageHeader title="部门管理" subtitle="维护组织架构；部门下仍有员工时不允许删除。">
      <template #actions>
        <n-button type="primary" @click="openCreate">
          <template #icon><AppIcon name="plus" :size="15" /></template>
          新增部门
        </n-button>
      </template>
    </PageHeader>

    <div class="card mt-5 p-5">
      <div class="mb-4 flex flex-wrap items-center gap-3">
        <n-input v-model:value="keyword" placeholder="搜索部门名称" clearable style="width: 240px">
          <template #prefix><AppIcon name="search" :size="15" class="text-ink-3" /></template>
        </n-input>
        <span class="pill pill-slate">共 {{ filtered.length }} 个部门</span>
        <span class="ml-auto text-[12px] text-ink-3">数据来源 /depts</span>
      </div>

      <n-data-table
        :columns="columns"
        :data="filtered"
        :loading="deptsQuery.isPending.value"
        :bordered="false"
        :row-key="(row) => row.id"
      >
        <template #empty>
          <div class="py-10 text-center">
            <p class="text-[13px] text-ink-2">还没有部门数据</p>
            <p class="mt-1 text-[12px] text-ink-3">点击右上角「新增部门」开始创建</p>
          </div>
        </template>
      </n-data-table>
    </div>

    <n-modal v-model:show="showModal" preset="card" :title="form.id ? '编辑部门' : '新增部门'" style="width: 420px">
      <n-form label-placement="top">
        <n-form-item label="部门名称">
          <n-input v-model:value="form.name" placeholder="例如：教研部" maxlength="20" show-count @keyup.enter="submit" />
        </n-form-item>
      </n-form>

      <template #footer>
        <div class="flex justify-end gap-2">
          <n-button @click="showModal = false">取消</n-button>
          <n-button type="primary" :loading="saving" @click="submit">保存</n-button>
        </div>
      </template>
    </n-modal>
  </div>
</template>
