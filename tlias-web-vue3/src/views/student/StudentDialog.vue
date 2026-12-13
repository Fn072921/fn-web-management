<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useMessage } from 'naive-ui'
import { useQuery, useQueryClient } from '@tanstack/vue-query'
import { clazzApi } from '@/api/clazz'
import { studentApi } from '@/api/student'
import { DEGREE_OPTIONS, GENDER_OPTIONS } from '@/constants/dict'

const props = defineProps({
  show: { type: Boolean, default: false },
  studentId: { type: Number, default: null },
})
const emit = defineEmits(['update:show', 'saved'])

const message = useMessage()
const queryClient = useQueryClient()

const visible = computed({
  get: () => props.show,
  set: (value) => emit('update:show', value),
})

const clazzQuery = useQuery({ queryKey: ['clazzs', 'all'], queryFn: clazzApi.all })
const clazzOptions = computed(() =>
  (clazzQuery.data.value || []).map((item) => ({ label: item.name, value: item.id })),
)

const loading = ref(false)
const saving = ref(false)
const errors = reactive({})

const form = reactive({
  id: null,
  name: '',
  no: '',
  gender: null,
  phone: '',
  idCard: '',
  isCollege: 1,
  address: '',
  degree: null,
  graduationDate: null,
  clazzId: null,
})

const isEdit = computed(() => Boolean(form.id))

function resetForm() {
  Object.keys(errors).forEach((key) => delete errors[key])
  Object.assign(form, {
    id: null,
    name: '',
    no: '',
    gender: null,
    phone: '',
    idCard: '',
    isCollege: 1,
    address: '',
    degree: null,
    graduationDate: null,
    clazzId: null,
  })
}

watch(
  () => props.show,
  async (open) => {
    if (!open) return
    resetForm()
    if (!props.studentId) return
    loading.value = true
    try {
      const data = await studentApi.detail(props.studentId)
      Object.assign(form, {
        id: data?.id ?? null,
        name: data?.name ?? '',
        no: data?.no ?? '',
        gender: data?.gender ?? null,
        phone: data?.phone ?? '',
        idCard: data?.idCard ?? '',
        isCollege: data?.isCollege ?? 1,
        address: data?.address ?? '',
        degree: data?.degree ?? null,
        graduationDate: data?.graduationDate ?? null,
        clazzId: data?.clazzId ?? null,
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
  if (!form.name.trim()) errors.name = '请输入学员姓名'
  if (!form.no.trim()) errors.no = '请输入学号'
  else if (form.no.trim().length > 10) errors.no = '学号最长为 10 位'
  if (form.gender === null) errors.gender = '请选择性别'
  if (!form.phone.trim()) errors.phone = '请输入手机号'
  else if (!/^1\d{10}$/.test(form.phone)) errors.phone = '手机号应为 11 位数字'
  if (!form.idCard.trim()) errors.idCard = '请输入身份证号'
  else if (!/^\d{17}[\dXx]$/.test(form.idCard)) errors.idCard = '身份证号应为 18 位'
  if (form.degree === null) errors.degree = '请选择最高学历'
  if (!form.graduationDate) errors.graduationDate = '请选择毕业时间'
  if (form.clazzId === null) errors.clazzId = '请选择所属班级'
  return Object.keys(errors).length === 0
}

async function submit() {
  if (!validate()) return
  saving.value = true
  const payload = {
    id: form.id ?? undefined,
    name: form.name.trim(),
    no: form.no.trim(),
    gender: form.gender,
    phone: form.phone.trim(),
    idCard: form.idCard.trim(),
    isCollege: form.isCollege,
    address: form.address.trim() || undefined,
    degree: form.degree,
    graduationDate: form.graduationDate,
    clazzId: form.clazzId,
  }
  try {
    if (isEdit.value) await studentApi.update(payload)
    else await studentApi.create(payload)
    message.success(isEdit.value ? '学员信息已更新' : '学员已添加')
    queryClient.invalidateQueries({ queryKey: ['students'] })
    queryClient.invalidateQueries({ queryKey: ['report'] })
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
  <n-drawer v-model:show="visible" :width="600" placement="right" :mask-closable="false">
    <n-drawer-content :title="isEdit ? '编辑学员' : '新增学员'" closable>
      <n-spin :show="loading">
        <div class="grid grid-cols-1 gap-x-4 sm:grid-cols-2">
          <n-form-item
            label="姓名"
            :feedback="errors.name"
            :validation-status="errors.name ? 'error' : undefined"
            class="!mb-1"
          >
            <n-input v-model:value="form.name" placeholder="学员姓名" />
          </n-form-item>

          <n-form-item
            label="学号"
            :feedback="errors.no"
            :validation-status="errors.no ? 'error' : undefined"
            class="!mb-1"
          >
            <n-input v-model:value="form.no" placeholder="最多 10 位，如 2024010801" maxlength="10" />
          </n-form-item>

          <n-form-item
            label="性别"
            :feedback="errors.gender"
            :validation-status="errors.gender ? 'error' : undefined"
            class="!mb-1"
          >
            <n-select v-model:value="form.gender" :options="GENDER_OPTIONS" placeholder="请选择" />
          </n-form-item>

          <n-form-item
            label="手机号"
            :feedback="errors.phone"
            :validation-status="errors.phone ? 'error' : undefined"
            class="!mb-1"
          >
            <n-input v-model:value="form.phone" placeholder="11 位手机号" maxlength="11" />
          </n-form-item>

          <n-form-item
            label="身份证号"
            :feedback="errors.idCard"
            :validation-status="errors.idCard ? 'error' : undefined"
            class="!mb-1"
          >
            <n-input v-model:value="form.idCard" placeholder="18 位身份证号" maxlength="18" />
          </n-form-item>

          <n-form-item label="生源类型" class="!mb-1">
            <div class="flex items-center gap-3">
              <n-switch v-model:value="form.isCollege" :checked-value="1" :unchecked-value="0" />
              <span class="text-[12.5px] text-ink-2">{{ form.isCollege === 1 ? '院校生' : '社招生' }}</span>
            </div>
          </n-form-item>

          <n-form-item
            label="最高学历"
            :feedback="errors.degree"
            :validation-status="errors.degree ? 'error' : undefined"
            class="!mb-1"
          >
            <n-select v-model:value="form.degree" :options="DEGREE_OPTIONS" placeholder="请选择" />
          </n-form-item>

          <n-form-item
            label="毕业时间"
            :feedback="errors.graduationDate"
            :validation-status="errors.graduationDate ? 'error' : undefined"
            class="!mb-1"
          >
            <n-date-picker
              v-model:formatted-value="form.graduationDate"
              type="date"
              value-format="yyyy-MM-dd"
              placeholder="选择毕业日期"
              class="w-full"
              clearable
            />
          </n-form-item>

          <n-form-item
            label="所属班级"
            :feedback="errors.clazzId"
            :validation-status="errors.clazzId ? 'error' : undefined"
            class="!mb-1"
          >
            <n-select v-model:value="form.clazzId" :options="clazzOptions" placeholder="请选择班级" filterable />
          </n-form-item>

          <n-form-item label="联系地址" class="!mb-1 sm:col-span-2">
            <n-input v-model:value="form.address" placeholder="例如：广东省东莞市松山湖" />
          </n-form-item>
        </div>
      </n-spin>

      <template #footer>
        <div class="flex justify-end gap-2">
          <n-button @click="visible = false">取消</n-button>
          <n-button type="primary" :loading="saving" @click="submit">保存</n-button>
        </div>
      </template>
    </n-drawer-content>
  </n-drawer>
</template>
