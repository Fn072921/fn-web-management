<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useMessage } from 'naive-ui'
import { useQuery, useQueryClient } from '@tanstack/vue-query'
import AppIcon from '@/components/icons/AppIcon.vue'
import { clazzApi } from '@/api/clazz'
import { empApi } from '@/api/emp'
import { JOB_MAP, SUBJECT_OPTIONS, labelOf } from '@/constants/dict'

const props = defineProps({
  show: { type: Boolean, default: false },
  clazzId: { type: Number, default: null },
})
const emit = defineEmits(['update:show', 'saved'])

const message = useMessage()
const queryClient = useQueryClient()

const visible = computed({
  get: () => props.show,
  set: (value) => emit('update:show', value),
})

const empsQuery = useQuery({ queryKey: ['emps', 'all'], queryFn: empApi.all })
const masterOptions = computed(() =>
  (empsQuery.data.value || [])
    .filter((item) => item.job === 1)
    .map((item) => ({ label: `${item.name}（${labelOf(JOB_MAP, item.job)}）`, value: item.id })),
)

const loading = ref(false)
const saving = ref(false)
const errors = reactive({})

const form = reactive({
  id: null,
  name: '',
  room: '',
  masterId: null,
  subject: null,
  beginDate: null,
  endDate: null,
})

const isEdit = computed(() => Boolean(form.id))

function resetForm() {
  Object.keys(errors).forEach((key) => delete errors[key])
  Object.assign(form, {
    id: null,
    name: '',
    room: '',
    masterId: null,
    subject: null,
    beginDate: null,
    endDate: null,
  })
}

watch(
  () => props.show,
  async (open) => {
    if (!open) return
    resetForm()
    if (!props.clazzId) return
    loading.value = true
    try {
      const data = await clazzApi.detail(props.clazzId)
      Object.assign(form, {
        id: data?.id ?? null,
        name: data?.name ?? '',
        room: data?.room ?? '',
        masterId: data?.masterId ?? null,
        subject: data?.subject ?? null,
        beginDate: data?.beginDate ?? null,
        endDate: data?.endDate ?? null,
      })
    } catch {
      // 统一提示
    } finally {
      loading.value = false
    }
  },
)

function validate() {
  Object.keys(errors).forEach((key) => delete errors[key])
  if (!form.name.trim()) errors.name = '请输入班级名称'
  if (!form.room.trim()) errors.room = '请输入班级教室'
  if (form.masterId === null) errors.masterId = '请选择班主任'
  if (form.subject === null) errors.subject = '请选择学科'
  if (!form.beginDate) errors.beginDate = '请选择开课时间'
  if (!form.endDate) errors.endDate = '请选择结课时间'
  if (form.beginDate && form.endDate && form.beginDate > form.endDate) {
    errors.endDate = '结课时间不能早于开课时间'
  }
  return Object.keys(errors).length === 0
}

async function submit() {
  if (!validate()) return
  saving.value = true
  const payload = {
    id: form.id ?? undefined,
    name: form.name.trim(),
    room: form.room.trim(),
    masterId: form.masterId,
    subject: form.subject,
    beginDate: form.beginDate,
    endDate: form.endDate,
    updateTime: new Date().toISOString().slice(0, 19),
  }
  try {
    if (isEdit.value) await clazzApi.update(payload)
    else await clazzApi.create(payload)
    message.success(isEdit.value ? '班级信息已更新' : '班级已创建')
    queryClient.invalidateQueries({ queryKey: ['clazzs'] })
    emit('saved')
    visible.value = false
  } catch {
    // 统一提示
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <n-modal
    v-model:show="visible"
    preset="card"
    :title="isEdit ? '编辑班级' : '新增班级'"
    style="width: 560px"
    :bordered="false"
  >
    <n-spin :show="loading">
      <div class="grid grid-cols-1 gap-x-4 sm:grid-cols-2">
        <n-form-item
          label="班级名称"
          :feedback="errors.name"
          :validation-status="errors.name ? 'error' : undefined"
          class="!mb-1"
        >
          <n-input v-model:value="form.name" placeholder="例如：Java 就业 88 期" />
        </n-form-item>

        <n-form-item
          label="班级教室"
          :feedback="errors.room"
          :validation-status="errors.room ? 'error' : undefined"
          class="!mb-1"
        >
          <n-input v-model:value="form.room" placeholder="例如：302 教室" />
        </n-form-item>

        <n-form-item
          label="班主任"
          :feedback="errors.masterId"
          :validation-status="errors.masterId ? 'error' : undefined"
          class="!mb-1"
        >
          <n-select v-model:value="form.masterId" :options="masterOptions" placeholder="仅显示职位为班主任的员工" filterable />
        </n-form-item>

        <n-form-item
          label="学科"
          :feedback="errors.subject"
          :validation-status="errors.subject ? 'error' : undefined"
          class="!mb-1"
        >
          <n-select v-model:value="form.subject" :options="SUBJECT_OPTIONS" placeholder="请选择学科" />
        </n-form-item>

        <n-form-item
          label="开课时间"
          :feedback="errors.beginDate"
          :validation-status="errors.beginDate ? 'error' : undefined"
          class="!mb-1"
        >
          <n-date-picker
            v-model:formatted-value="form.beginDate"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="选择开课日期"
            class="w-full"
            clearable
          />
        </n-form-item>

        <n-form-item
          label="结课时间"
          :feedback="errors.endDate"
          :validation-status="errors.endDate ? 'error' : undefined"
          class="!mb-1"
        >
          <n-date-picker
            v-model:formatted-value="form.endDate"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="选择结课日期"
            class="w-full"
            clearable
          />
        </n-form-item>
      </div>
    </n-spin>

    <template #footer>
      <div class="flex justify-end gap-2">
        <n-button @click="visible = false">取消</n-button>
        <n-button type="primary" :loading="saving" @click="submit">保存</n-button>
      </div>
    </template>
  </n-modal>
</template>
